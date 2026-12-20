-- 用户头像：保存对外可访问的相对地址，实际文件由 AvatarStorage 落到本地目录
ALTER TABLE users ADD COLUMN avatar_url VARCHAR(255);
