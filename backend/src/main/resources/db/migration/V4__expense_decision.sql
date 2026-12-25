-- 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
ALTER TABLE fms_expense_claim
  ADD COLUMN reviewed_by VARCHAR(40),
  ADD COLUMN reviewed_at DATETIME(6),
  ADD COLUMN decision_note VARCHAR(160),
  ADD COLUMN budget_ref VARCHAR(32),
  ADD COLUMN reserved_after DECIMAL(16,2);
CREATE INDEX idx_claim_review ON fms_expense_claim(status,reviewed_at);

ALTER TABLE fms_expense_claim ADD COLUMN request_key VARCHAR(48);
CREATE UNIQUE INDEX uk_expense_actor_request ON fms_expense_claim(submitted_by, request_key);
