const fs = require('node:fs');
const path = require('node:path');
const cp = require('node:child_process');

const root = path.resolve(__dirname, '..');
const map = {
  '1_5d7ac2fad9a59e16084b1460c4fd62a4.png': 'nova-logo.png',
  '2_bb980e63f54a5ead2e0e07ad5c115bed.png': 'nova-logo-small.png',
  '3_5ed09dd2d6ebc66a1c9bfc1d7d4553d8.png': 'nova-banner-1.png',
  '4_f744cc53a1d4f49968f0b3204015acc8.png': 'nova-banner-2.png',
  '5_441591f72bac33377bd0616a035abe23.png': 'nova-banner-3.png',
  '6_9a0bec46d35287961375ebc62c3bf895.png': 'nova-banner-4.png',
  '7_add72d6b6a83dbca4a9310f099f3fdd8.png': 'nova-menu-seckill.png',
  '8_a7cbebe9b3f78b6ce8ab803962883151.png': 'nova-menu-group.png',
  '9_bc0861ffee8ffdf14252441672d08771.png': 'nova-menu-category.png',
  '10_0a24117b066abd20953a5dc513c0b79d.png': 'nova-menu-points.png',
  '11_3248b7eb8482ef55362b6b379ba23e71.png': 'nova-menu-history.png',
  '12_ac8eb548ea49297647bdbe9a3444f3d9.png': 'nova-menu-bargain.png',
  '13_ba30cc3b5e912f4333694bc90dcd0951.png': 'nova-menu-coupon.png',
  '14_67b2a0aca0dc9861130225899b4511a7.png': 'nova-menu-article.png',
  '15_8bf9bb09f2cd0f6fe8f23804d621b90f.png': 'nova-menu-order.png',
  '16_97626e963443ca2650970f01209a6c5f.png': 'nova-menu-sign.png',
  '17_947d5df85dd799fe496864f196f3469b.png': 'nova-hotspot.png',
  '18_74912b64004f9f9301df9c09792303e4.png': 'nova-header-group.png',
  '19_c6fd12d1388b7c9288e0f747dbdb16e2.png': 'nova-title-blank.png',
  '20_c69a53e21be1ea43d9a1b2c1e2bd94d5.png': 'nova-header-seckill.png',
  'bargainBg.png': 'nova-header-bargain.png',
  '21_5ae4f6a3f8bf153beb849e02e14b5c40.png': 'nova-product-watch.png',
  '22_5b64e6584c06020347a5fa58af79d42a.png': 'nova-product-headphones.png',
  '23_cf5414089d598d064b0a4d7154a4f491.png': 'nova-product-sneaker.png',
  '24_3b570808fc3593aa51b2a94ceaba3e6f.png': 'nova-product-bag.png',
  'cf5414089d598d064b0a4d7154a4f491.png': 'nova-product-sneaker.png',
  '3b570808fc3593aa51b2a94ceaba3e6f.png': 'nova-product-bag.png',
  '5b64e6584c06020347a5fa58af79d42a.png': 'nova-product-headphones.png',
  '26_30f209602801ba26f22e347ba0283719.png': 'nova-tab-home-on.png',
  '27_5e5ff78e4c8e822bfde5bb0a67592db2.png': 'nova-tab-home-off.png',
  '28_cd6b3ba16d1b1295d1ce107a265205cd.png': 'nova-tab-category-on.png',
  '29_2ea813aad1334220ecf95cfae8d92b53.png': 'nova-tab-category-off.png',
  '30_a9b6ed1a16d54b977a2cf56f4e33229a.png': 'nova-tab-mine-on.png',
  '31_9d09bc7d348db158578ef92dccfa6e99.png': 'nova-tab-mine-off.png',
  '32_76b11cecc251d7607eeba40a120401a5.png': 'nova-bg.png',
  '33_f7ff1ea8178625c7502029feac5b6474.png': 'nova-member-account.png',
  '34_e1139ab6c78ad46d8573507b7de0e6cd.png': 'nova-member-profile.png',
};
const base = '/local/web-mall/theme/';
const productBase = '/local/web-mall/product/';
function targetUrl(newName) {
  return newName.startsWith('nova-product-') ? `${productBase}${newName}` : `${base}${newName}`;
}
const cartOn = `${base}nova-tab-cart-on.png`;
const cartOff = `${base}nova-tab-cart-off.png`;

function transform(node, pathStr, compNames = {}) {
  if (typeof node === 'string') {
    if (node.startsWith('data:image/')) {
      if (pathStr.includes('.menuList.2.imgList.0')) return cartOn;
      if (pathStr.includes('.menuList.2.imgList.1')) return cartOff;
      if (
        pathStr.includes('imgConfig.url')
        || pathStr.includes('imgColorConfig.url')
      ) {
        const match = /^\.value\.([^.]+)\./.exec(pathStr);
        const compName = match ? compNames[match[1]] : '';
        if (compName === 'bargain') {
          return `${base}nova-title-bargain.png`;
        }
        return `${base}nova-title-blank.png`;
      }
      return node;
    }
    for (const [oldName, newName] of Object.entries(map)) {
      if (node.includes(oldName)) {
        node = node.split(oldName).join(targetUrl(newName));
      }
    }
    return node;
  }
  if (Array.isArray(node)) {
    return node.map((value, index) => transform(value, `${pathStr}.${index}`, compNames));
  }
  if (node && typeof node === 'object') {
    const out = {};
    for (const key of Object.keys(node)) {
      out[key] = transform(node[key], `${pathStr}.${key}`, compNames);
    }
    return out;
  }
  return node;
}

function componentNamesOf(page) {
  const names = {};
  const values = page && page.value ? page.value : {};
  for (const key of Object.keys(values)) {
    if (values[key] && values[key].name) names[key] = values[key].name;
  }
  return names;
}

// 1) update default theme templates
const tplDir = path.join(root, 'portal-mall/src/main/resources/decorate/default-theme');
for (const file of fs.readdirSync(tplDir).filter((name) => name.endsWith('.json'))) {
  const filePath = path.join(tplDir, file);
  const parsed = JSON.parse(fs.readFileSync(filePath, 'utf8'));
  const next = transform(parsed, '', componentNamesOf(parsed));
  fs.writeFileSync(filePath, `${JSON.stringify(next, null, 2)}\n`, 'utf8');
  console.log('updated template', file);
}

// 2) update current theme pages and splash ad in DB
function q(sql) {
  return cp.execSync(
    'docker exec -i mysql8 mysql -uroot -p123456 --default-character-set=utf8mb4 --raw -N portal-service',
    { input: sql, stdio: ['pipe', 'pipe', 'ignore'] },
  ).toString().trim();
}
const rows = q(
  "SELECT CONCAT(type, ':', id, ':', theme_id) FROM mall_decorate_theme_page",
).split(/\r?\n/).filter(Boolean);
let sql = 'SET NAMES utf8mb4;\n';
for (const row of rows) {
  const [type, id, themeId] = row.split(':');
  const raw = q(`SELECT data FROM mall_decorate_theme_page WHERE id = ${id}`);
  const parsed = JSON.parse(raw);
  const next = transform(parsed, '', componentNamesOf(parsed));
  const json = JSON.stringify(next, null, 2);
  const escaped = json.replace(/\\/g, '\\\\').replace(/'/g, "\\'");
  sql += `UPDATE mall_decorate_theme_page SET data = '${escaped}' WHERE id = ${id};\n`;
  console.log('prepared page', type, id, 'theme', themeId, json.length);
}
const adsRaw = q('SELECT ads FROM mall_decorate_splash LIMIT 1');
if (adsRaw) {
  const ads = JSON.parse(adsRaw);
  const nextAds = ads.map((item) => ({ ...item, image: `${base}nova-splash.png` }));
  const json = JSON.stringify(nextAds);
  const escaped = json.replace(/\\/g, '\\\\').replace(/'/g, "\\'");
  sql += `UPDATE mall_decorate_splash SET ads = '${escaped}';\n`;
  console.log('prepared splash');
}
fs.writeFileSync(path.join(root, 'tmp-update-theme.sql'), sql, 'utf8');
console.log('wrote tmp-update-theme.sql');
