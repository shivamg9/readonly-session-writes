DELETE FROM preview_audits;
DELETE FROM order_summaries;
DELETE FROM customer_profiles;
DELETE FROM accounts;
INSERT INTO accounts (id, display_name, balance_cents, preview_run_count) VALUES
  (1, 'Ada Lovelace', 4200, 0),
  (2, 'Grace Hopper', 7300, 0),
  (3, 'Linus Torvalds', 1100, 0);
INSERT INTO customer_profiles (id, tagline, last_audit_code) VALUES
  (1, 'Ada compiler notes', 'none'),
  (2, 'Grace systems notes', 'none'),
  (3, 'Linus kernel notes', 'none');
INSERT INTO order_summaries (id, summary_label, preview_receipt_count) VALUES
  (1, 'Ada 1843 order', 0),
  (2, 'Grace 1952 order', 0),
  (3, 'Linus 1991 order', 0);
