-- Optional local sample data. Apply only after Flyway has migrated the database.
INSERT INTO "Users" (user_id, msi_id, last_name, first_name, middle_name, date_of_birth, role, created_at)
VALUES
    (-1, 'demo-seller', 'Demo', 'Seller', '', DATE '1990-01-01', 'Client', CURRENT_TIMESTAMP),
    (-2, 'demo-buyer', 'Demo', 'Buyer', '', DATE '1990-01-01', 'Client', CURRENT_TIMESTAMP),
    (-3, 'demo-manager', 'Demo', 'Manager', '', DATE '1990-01-01', 'Manager', CURRENT_TIMESTAMP),
    (-4, 'demo-risk', 'Demo', 'Reviewer', '', DATE '1990-01-01', 'RiskManager', CURRENT_TIMESTAMP)
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO "PropertyOffers" AS saved (offer_id, seller_id, title, category, brand, model, description, price, image_utr, created_at)
VALUES
    (-6, -1, 'Toyota Corolla', 'Car', 'Toyota', 'Corolla', '2022 · 1,8 л, гибрид · автомат · жемчужно-белый', 75900.00, '/demo/cars/toyota-corolla.webp', CURRENT_TIMESTAMP),
    (-5, -1, 'Volkswagen Tiguan', 'Car', 'Volkswagen', 'Tiguan', '2023 · 2,0 л, бензин · автомат · графитовый серый', 92000.00, '/demo/cars/volkswagen-tiguan.webp', CURRENT_TIMESTAMP),
    (-4, -1, 'BMW 3 Series', 'Car', 'BMW', '3 Series', '2022 · 2,0 л, бензин · автомат · чёрный', 115500.00, '/demo/cars/bmw-3-series.webp', CURRENT_TIMESTAMP),
    (-3, -1, 'Hyundai Tucson', 'Car', 'Hyundai', 'Tucson', '2023 · 1,6 л, бензин · автомат · серебристый', 80950.00, '/demo/cars/hyundai-tucson.webp', CURRENT_TIMESTAMP),
    (-2, -1, 'Kia Sportage', 'Car', 'Kia', 'Sportage', '2022 · 1,6 л, бензин · автомат · тёмно-зелёный', 87500.00, '/demo/cars/kia-sportage.webp', CURRENT_TIMESTAMP),
    (-1, -1, 'Demo Volvo XC60', 'Car', 'Volvo', 'XC60', '2021 · 2,0 л, дизель · автомат · кристально-белый', 25000.00, '/demo/cars/volvo-xc60.webp', CURRENT_TIMESTAMP)
-- Fill in the original demo listing only if it still has its original content.
ON CONFLICT (offer_id) DO UPDATE
SET description = EXCLUDED.description, image_utr = EXCLUDED.image_utr
WHERE saved.offer_id = -1 AND saved.seller_id = EXCLUDED.seller_id AND saved.title = EXCLUDED.title
    AND saved.category = EXCLUDED.category AND saved.brand = EXCLUDED.brand
    AND saved.model = EXCLUDED.model AND saved.price = EXCLUDED.price
    AND saved.description IS NULL AND saved.image_utr IS NULL AND saved.status = 'active';
