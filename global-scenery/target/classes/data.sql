-- 分类：自然类型
INSERT OR IGNORE INTO categories (id, name, type, parent_id, description) VALUES
(1, '山脉', 'nature', NULL, '雄伟壮丽的山脉风光'),
(2, '海洋', 'nature', NULL, '浩瀚无垠的海洋景色'),
(3, '森林', 'nature', NULL, '茂密翠绿的森林景观'),
(4, '湖泊', 'nature', NULL, '平静如镜的湖泊风光'),
(5, '沙漠', 'nature', NULL, '广袤无垠的沙漠地貌'),
(6, '瀑布', 'nature', NULL, '奔腾不息的瀑布奇观');

-- 分类：地区
INSERT OR IGNORE INTO categories (id, name, type, parent_id, description) VALUES
(10, '亚洲', 'region', NULL, '亚洲地区自然景观'),
(11, '欧洲', 'region', NULL, '欧洲地区自然景观'),
(12, '北美洲', 'region', NULL, '北美洲自然景观'),
(13, '南美洲', 'region', NULL, '南美洲自然景观'),
(14, '非洲', 'region', NULL, '非洲地区自然景观'),
(15, '大洋洲', 'region', NULL, '大洋洲自然景观'),
(16, '南极洲', 'region', NULL, '南极洲冰雪奇观');

-- 标签
INSERT OR IGNORE INTO tags (id, name) VALUES
(1, '日出'),
(2, '日落'),
(3, '星空'),
(4, '雪景'),
(5, '红叶'),
(6, '极光'),
(7, '海滩'),
(8, '云雾'),
(9, '野花'),
(10, '野生动物');
