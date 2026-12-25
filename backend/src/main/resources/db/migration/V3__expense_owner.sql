-- 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
ALTER TABLE fms_expense_claim ADD COLUMN submitted_by VARCHAR(40);
CREATE INDEX idx_expense_owner_date ON fms_expense_claim(submitted_by,expense_date,id);
