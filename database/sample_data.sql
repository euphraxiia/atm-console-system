INSERT INTO users (username, password_hash, full_name, created_at)
VALUES
    ('alice', 'MTIzNA==', 'Alice Mokoena', strftime('%s', 'now')),
    ('bob',   'MTIzNA==', 'Bob Naidoo',   strftime('%s', 'now'));

INSERT INTO accounts (user_id, account_type, balance, currency, created_at)
VALUES
    (1, 'CHECKING', 2500.00, 'ZAR', strftime('%s', 'now')),
    (1, 'SAVINGS',  5000.00, 'ZAR', strftime('%s', 'now')),
    (2, 'CHECKING', 1500.00, 'ZAR', strftime('%s', 'now'));

INSERT INTO transactions (account_id, transaction_type, amount, currency, timestamp, description)
VALUES
    (1, 'DEPOSIT',     2500.00, 'ZAR', strftime('%s', 'now', '-2 days'), 'Initial deposit'),
    (1, 'WITHDRAWAL',  -500.00, 'ZAR', strftime('%s', 'now', '-1 days'), 'ATM cash'),
    (2, 'DEPOSIT',     5000.00, 'ZAR', strftime('%s', 'now', '-1 days'), 'Salary'),
    (3, 'DEPOSIT',     1500.00, 'ZAR', strftime('%s', 'now', '-3 days'), 'Initial deposit');

