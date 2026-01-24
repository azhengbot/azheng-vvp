-- 删除用户表中的 profile 字段
-- 修复 JSONB 类型问题

-- 删除 profile 字段
ALTER TABLE users DROP COLUMN IF EXISTS profile;