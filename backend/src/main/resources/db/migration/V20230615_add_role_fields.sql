-- 添加角色表缺失字段的迁移脚本
ALTER TABLE sys_role
    ADD COLUMN sort INT DEFAULT 0 COMMENT '角色排序',
    ADD COLUMN data_scope INT DEFAULT 0 COMMENT '数据范围：0-全部数据权限，1-本部门数据权限，2-本部门及以下数据权限，3-个人数据权限',
    ADD COLUMN status INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用';

-- 更新现有数据的默认值
UPDATE sys_role SET status = 1 WHERE status IS NULL;