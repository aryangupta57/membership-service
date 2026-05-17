INSERT INTO membership_tier (name, display_name, description, priority) VALUES
('SILVER', 'Silver Membership', 'Basic membership with essential benefits', 1),
('GOLD', 'Gold Membership', 'Premium membership with extra perks', 2),
('PLATINUM', 'Platinum Membership', 'Ultimate membership with all benefits', 3);

INSERT INTO membership_duration (name, display_name, duration_days) VALUES
('MONTHLY', '1 Month', 30),
('QUARTERLY', '3 Months', 90),
('HALF_YEARLY', '6 Months', 180),
('YEARLY', '12 Months', 365);

INSERT INTO tier_pricing (tier_id, duration_id, price, discount_text) VALUES
(1, 1, 99.00, NULL), (1, 2, 249.00, 'Save 48'), (1, 3, 449.00, 'Save 145'), (1, 4, 799.00, 'Save 389'),
(2, 1, 199.00, NULL), (2, 2, 499.00, 'Save 98'), (2, 3, 899.00, 'Save 295'), (2, 4, 1499.00, 'Save 889'),
(3, 1, 349.00, NULL), (3, 2, 899.00, 'Save 148'), (3, 3, 1599.00, 'Save 495'), (3, 4, 2799.00, 'Save 1389');

INSERT INTO benefit_type (code, display_name, description, value_type) VALUES
('FREE_DELIVERY', 'Free Delivery', 'Free delivery on eligible orders', 'BOOLEAN'),
('CASHBACK_PERCENT', 'Cashback', 'Percentage cashback on orders', 'PERCENTAGE'),
('EXTRA_DISCOUNT', 'Extra Discount', 'Additional discount on items', 'PERCENTAGE'),
('EARLY_ACCESS', 'Early Sale Access', 'Access to sales before others', 'BOOLEAN'),
('EXCLUSIVE_DEALS', 'Exclusive Deals', 'Access to member-only deals', 'BOOLEAN'),
('PRIORITY_SUPPORT', 'Priority Support', 'Faster customer support', 'BOOLEAN');

INSERT INTO tier_benefit (tier_id, benefit_type_id, benefit_value, config) VALUES
(1, 1, 'true', '{"min_order_value": 199}'), (1, 2, '5', '{"max_cap": 50}'), (1, 5, 'true', NULL),
(2, 1, 'true', '{"min_order_value": 99}'), (2, 2, '10', '{"max_cap": 150}'), (2, 3, '5', '{"categories": ["GROCERY"]}'), (2, 4, 'true', '{"hours_before": 12}'), (2, 5, 'true', NULL),
(3, 1, 'true', '{"min_order_value": 0}'), (3, 2, '15', '{"max_cap": 300}'), (3, 3, '10', '{"categories": ["ALL"]}'), (3, 4, 'true', '{"hours_before": 24}'), (3, 5, 'true', NULL), (3, 6, 'true', '{"response_hours": 1}');

INSERT INTO qualification_rule_type (code, display_name, description, value_type, supported_operators) VALUES
('ORDER_COUNT', 'Order Count', 'Number of orders in period', 'NUMBER', '["GTE", "LTE", "EQ"]'),
('ORDER_VALUE', 'Total Order Value', 'Total spend in period', 'NUMBER', '["GTE", "LTE", "EQ"]'),
('USER_COHORT', 'User Cohort', 'User belongs to specific cohort', 'LIST', '["IN", "NOT_IN"]');

INSERT INTO tier_qualification_rule (tier_id, rule_type_id, rule_operator, rule_value, config) VALUES
(2, 1, 'GTE', '10', '{"period_days": 30}'),
(2, 2, 'GTE', '3000', '{"period_days": 30}'),
(2, 3, 'IN', '', '{"cohorts": ["EARLY_ADOPTER", "PREMIUM"]}'),
(3, 1, 'GTE', '25', '{"period_days": 30}'),
(3, 2, 'GTE', '8000', '{"period_days": 30}'),
(3, 3, 'IN', '', '{"cohorts": ["VIP", "ENTERPRISE"]}');

INSERT INTO tier_qualification_config (tier_id, rule_combination, can_be_purchased) VALUES
(1, 'OR', TRUE), (2, 'OR', TRUE), (3, 'OR', TRUE);

INSERT INTO app_user (email, name, phone, cohort) VALUES
('rahul@email.com', 'Rahul Sharma', '9876543210', 'REGULAR'),
('priya@email.com', 'Priya Patel', '9876543211', 'EARLY_ADOPTER'),
('amit@email.com', 'Amit Singh', '9876543212', 'VIP');