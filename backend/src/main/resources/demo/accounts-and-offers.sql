INSERT INTO "Users" (user_id, msi_id, last_name, first_name, middle_name, date_of_birth, role, created_at)
VALUES
    (-1, 'demo-seller', 'Demo', 'Seller', '', DATE '1990-01-01', 'Client', CURRENT_TIMESTAMP),
    (-2, 'demo-buyer', 'Demo', 'Buyer', '', DATE '1990-01-01', 'Client', CURRENT_TIMESTAMP),
    (-3, 'demo-manager', 'Demo', 'Manager', '', DATE '1990-01-01', 'Manager', CURRENT_TIMESTAMP),
    (-4, 'demo-risk', 'Demo', 'Reviewer', '', DATE '1990-01-01', 'RiskManager', CURRENT_TIMESTAMP)
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO "PropertyOffers" (offer_id, seller_id, title, category, brand, model, price, created_at)
VALUES (-1, -1, 'Demo Volvo XC60', 'Car', 'Volvo', 'XC60', 25000.00, CURRENT_TIMESTAMP)
ON CONFLICT (offer_id) DO NOTHING;
