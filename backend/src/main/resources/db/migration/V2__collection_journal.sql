-- 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
CREATE TABLE fms_cash_receipt (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  account_id BIGINT NOT NULL,
  bank_trace VARCHAR(64) NOT NULL,
  payer VARCHAR(100) NOT NULL,
  amount DECIMAL(16,2) NOT NULL,
  value_date DATE NOT NULL,
  entered_by VARCHAR(40) NOT NULL,
  entered_at DATETIME(6) NOT NULL,
  note VARCHAR(200) NOT NULL,
  balance_before DECIMAL(16,2) NOT NULL,
  free_before DECIMAL(16,2) NOT NULL,
  reversal_balance DECIMAL(16,2),
  reversal_free DECIMAL(16,2),
  reversed_by VARCHAR(40),
  reversed_at DATETIME(6),
  reversal_reason VARCHAR(200),
  CONSTRAINT uk_cash_receipt UNIQUE (account_id,bank_trace),
  CONSTRAINT fk_cash_account FOREIGN KEY (account_id) REFERENCES fms_cash_account(id)
);
CREATE TABLE fms_receipt_line (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  receipt_id BIGINT NOT NULL,
  receivable_id BIGINT NOT NULL,
  amount DECIMAL(16,2) NOT NULL,
  collected_before DECIMAL(16,2) NOT NULL,
  CONSTRAINT fk_receipt FOREIGN KEY (receipt_id) REFERENCES fms_cash_receipt(id),
  CONSTRAINT fk_receivable FOREIGN KEY (receivable_id) REFERENCES fms_receivable(id),
  CONSTRAINT uk_receipt_ar UNIQUE(receipt_id,receivable_id)
);
CREATE INDEX idx_ar_ledger ON fms_receipt_line(receivable_id,receipt_id);
CREATE INDEX idx_receipt_date ON fms_cash_receipt(value_date,id);
CREATE INDEX idx_receipt_actor ON fms_cash_receipt(entered_by,entered_at);
