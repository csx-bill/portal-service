package com.bill.portal.system.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.client.ClientContextHolder;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.common.core.file.FileProperties;
import com.bill.portal.common.core.file.FileStorageService;
import com.bill.portal.system.dto.SysFileQuery;
import com.bill.portal.system.dto.SysFileUploadDTO;
import com.bill.portal.system.entity.SysFile;
import com.bill.portal.system.mapper.SysFileMapper;
import com.bill.portal.system.service.ISysFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SysFileServiceImpl extends ServiceImpl<SysFileMapper, SysFile> implements ISysFileService {

    private final FileStorageService fileStorageService;

    private final FileProperties properties;


    @Override
    public IPage<SysFile> pageFiles(IPage<SysFile> page, SysFileQuery query) {
        String clientId = ClientContextHolder.getClientId();
        LambdaQueryWrapper<SysFile> wrapper = new LambdaQueryWrapper<SysFile>()
                .eq(SysFile::getClientId, clientId)
                .eq(Objects.nonNull(query.getGroupId()), SysFile::getGroupId, query.getGroupId())
                .isNull(Boolean.TRUE.equals(query.getUngrouped()), SysFile::getGroupId)
                .like(StringUtils.hasText(query.getFileName()), SysFile::getFileName, query.getFileName())
                .eq(StringUtils.hasText(query.getDir()), SysFile::getDir, query.getDir())
                .orderByDesc(SysFile::getCreateTime);
        // 类型分类：image/video 按 MIME 前缀匹配，file 表示其余全部
        String category = query.getTypeCategory();
        if ("image".equals(category)) {
            wrapper.likeRight(SysFile::getType, "image/");
        } else if ("video".equals(category)) {
            wrapper.likeRight(SysFile::getType, "video/");
        } else if ("file".equals(category)) {
            wrapper.and(w -> w.notLikeRight(SysFile::getType, "image/")
                    .notLikeRight(SysFile::getType, "video/"));
        }
        IPage<SysFile> result = page(page, wrapper);
        return result;
    }


    @Override
    public SysFileUploadDTO uploadFile(MultipartFile file, String dir, Long groupId, String type) throws Exception {
        String clientId = ClientContextHolder.getClientId();
        String targetDir = normalizeDir(dir);
        String fileName = IdUtil.simpleUUID() + StrUtil.DOT + FileUtil.extName(file.getOriginalFilename());
        // 对原始文件名进行编码转换
        String originalFilename = new String(
                Objects.requireNonNull(file.getOriginalFilename()).getBytes(StandardCharsets.ISO_8859_1),
                StandardCharsets.UTF_8);

        fileStorageService.putObject(properties.getBucketName(), targetDir, fileName, file.getInputStream(), file.getSize(), file.getContentType());
        String accessUrl = fileStorageService.getAccessUrl(properties.getBucketName(), targetDir, fileName);

        SysFile sysFile = new SysFile();
        sysFile.setGroupId(groupId);
        sysFile.setFileName(fileName);
        sysFile.setBucketName(properties.getBucketName());
        sysFile.setDir(targetDir);
        sysFile.setOriginal(originalFilename);
        sysFile.setType(file.getContentType());
        sysFile.setFileSize(file.getSize());
        sysFile.setClientId(clientId);
        sysFile.setUrl(accessUrl);
        save(sysFile);

        SysFileUploadDTO result = new SysFileUploadDTO();
        result.setFileName(fileName);
        result.setUrl(accessUrl);
        return result;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteBatch(List<Long> ids, String clientId) {
        List<SysFile> files = listByIds(ids).stream()
                .filter(f -> clientId.equals(f.getClientId()))
                .toList();
        for (SysFile file : files) {
            // 物理文件路径包含上传时保存的自定义目录，必须按各自 dir 删除
            fileStorageService.deleteObject(properties.getBucketName(), file.getDir(), file.getFileName());
        }
        return removeByIds(files.stream().map(SysFile::getId).toList());
    }

    @Override
    public boolean moveBatch(List<Long> ids, Long groupId, String clientId) {
        List<SysFile> files = listByIds(ids).stream()
                .filter(f -> clientId.equals(f.getClientId()))
                .toList();
        for (SysFile f : files) {
            // 注意：groupId 为 null 时需要显式更新为 NULL，
            // MyBatis-Plus 的 updateById 默认忽略 null 字段，这里用 UpdateWrapper
            update(new LambdaUpdateWrapper<SysFile>()
                    .eq(SysFile::getId, f.getId())
                    .set(SysFile::getGroupId, groupId));
        }
        return true;
    }

    @Override
    public List<String> listDirs() {
        String clientId = ClientContextHolder.getClientId();
        List<SysFile> rows = list(new LambdaQueryWrapper<SysFile>()
                .select(SysFile::getDir)
                .eq(SysFile::getClientId, clientId)
                .isNotNull(SysFile::getDir)
                .groupBy(SysFile::getDir));
        return rows.stream()
                .map(SysFile::getDir)
                .filter(StringUtils::hasText)
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * 规范化自定义存储目录：去掉首尾 /、统一分隔符，禁止 .. 与非法字符。
     */
    private String normalizeDir(String dir) {
        if (!StringUtils.hasText(dir)) {
            return null;
        }
        String normalized = dir.trim().replace('\\', '/');
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        if (normalized.isEmpty()) {
            return null;
        }
        if (normalized.length() > 200) {
            throw new CheckedException("存储目录过长");
        }
        List<String> segments = new ArrayList<>();
        for (String raw : normalized.split("/")) {
            String segment = raw.trim();
            if (segment.isEmpty()) {
                continue;
            }
            if (".".equals(segment) || "..".equals(segment)) {
                throw new CheckedException("存储目录不能包含 . 或 ..");
            }
            if (containsIllegalDirChar(segment)) {
                throw new CheckedException("存储目录包含非法字符");
            }
            segments.add(segment);
        }
        return segments.isEmpty() ? null : String.join("/", segments);
    }

    private boolean containsIllegalDirChar(String segment) {
        for (int i = 0; i < segment.length(); i++) {
            char ch = segment.charAt(i);
            if (ch < 32 || ch == 127 || ":*?\"<>|".indexOf(ch) >= 0) {
                return true;
            }
        }
        return false;
    }
}
