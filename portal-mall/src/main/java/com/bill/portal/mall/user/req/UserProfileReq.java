package com.bill.portal.mall.user.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 商城用户本人资料修改
 */
@Data
@Schema(description = "商城用户本人资料修改")
public class UserProfileReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Size(max = 32, message = "昵称最长 32 字")
    @Schema(description = "昵称")
    private String nickname;

    @Size(max = 256, message = "头像地址过长")
    @Schema(description = "头像地址")
    private String avatar;

    @Schema(description = "性别：0 未知，1 男，2 女，3 保密")
    private Integer sex;

    @Size(max = 32, message = "生日格式不正确")
    @Schema(description = "生日")
    private String birthday;
}
