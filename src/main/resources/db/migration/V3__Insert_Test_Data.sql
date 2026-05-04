-- V3__Insert_Test_Data.sql
-- Insert test data for development and testing

-- Insert chocolate candies
INSERT INTO sweet (name, manufacturer, weight, sugar_content, calories, candy_type) 
VALUES ('Dark Chocolate Truffle', 'Lindor', 15.0, 35.0, 560.0, 'CHOCOLATE');
INSERT INTO chocolate_candy (id, cocoa_percentage, chocolate_type, filling_type)
VALUES (lastval(), 70.0, 'dark', 'caramel');

INSERT INTO sweet (name, manufacturer, weight, sugar_content, calories, candy_type) 
VALUES ('Milk Chocolate Bar', 'Alpen Gold', 100.0, 45.0, 530.0, 'CHOCOLATE');
INSERT INTO chocolate_candy (id, cocoa_percentage, chocolate_type, filling_type)
VALUES (lastval(), 35.0, 'milk', 'nuts');

INSERT INTO sweet (name, manufacturer, weight, sugar_content, calories, candy_type) 
VALUES ('White Chocolate Delight', 'Lindt', 50.0, 55.0, 540.0, 'CHOCOLATE');
INSERT INTO chocolate_candy (id, cocoa_percentage, chocolate_type, filling_type)
VALUES (lastval(), 0.0, 'white', 'fruity');

-- Insert hard candies
INSERT INTO sweet (name, manufacturer, weight, sugar_content, calories, candy_type) 
VALUES ('Mint Halls', 'Halls', 8.0, 90.0, 390.0, 'HARD_CANDY');
INSERT INTO hard_candy (id, flavor, hardness_level, shape)
VALUES (lastval(), 'mint', 8, 'round');

INSERT INTO sweet (name, manufacturer, weight, sugar_content, calories, candy_type) 
VALUES ('Lemon Drop', 'Haribo', 6.0, 85.0, 380.0, 'HARD_CANDY');
INSERT INTO hard_candy (id, flavor, hardness_level, shape)
VALUES (lastval(), 'lemon', 7, 'round');

INSERT INTO sweet (name, manufacturer, weight, sugar_content, calories, candy_type) 
VALUES ('Strawberry Star Candy', 'Perfetti', 10.0, 88.0, 390.0, 'HARD_CANDY');
INSERT INTO hard_candy (id, flavor, hardness_level, shape)
VALUES (lastval(), 'strawberry', 8, 'star');

-- Insert jelly candies
INSERT INTO sweet (name, manufacturer, weight, sugar_content, calories, candy_type) 
VALUES ('Gummy Bears Assorted', 'Haribo', 200.0, 65.0, 340.0, 'JELLY_CANDY');
INSERT INTO jelly_candy (id, gelatin_percentage, jell_type, has_sugar_coating, fruit_type)
VALUES (lastval(), 8.0, 'fruit', false, 'mixed');

INSERT INTO sweet (name, manufacturer, weight, sugar_content, calories, candy_type) 
VALUES ('Cola Jelly Bottles', 'Bassetts', 150.0, 70.0, 330.0, 'JELLY_CANDY');
INSERT INTO jelly_candy (id, gelatin_percentage, jell_type, has_sugar_coating, fruit_type)
VALUES (lastval(), 7.5, 'cola', true, 'none');

-- Insert nougat candies
INSERT INTO sweet (name, manufacturer, weight, sugar_content, calories, candy_type) 
VALUES ('Almond Nougat', 'Cote d''Or', 40.0, 48.0, 480.0, 'NOUGAT_CANDY');
INSERT INTO nougat_candy (id, milk_percentage, nut_percentage, nut_type, coating)
VALUES (lastval(), 25.0, 35.0, 'almonds', 'chocolate');

INSERT INTO sweet (name, manufacturer, weight, sugar_content, calories, candy_type) 
VALUES ('Honey Nougat Bar', 'Turrón', 100.0, 50.0, 470.0, 'NOUGAT_CANDY');
INSERT INTO nougat_candy (id, milk_percentage, nut_percentage, nut_type, coating)
VALUES (lastval(), 20.0, 40.0, 'hazelnuts', 'none');

-- Insert marmalade candies
INSERT INTO sweet (name, manufacturer, weight, sugar_content, calories, candy_type) 
VALUES ('Orange Marmalade', 'Haribo', 80.0, 72.0, 310.0, 'MARMALADE_CANDY');
INSERT INTO marmalade_candy (id, fruit_base, pectin_percentage, is_gelified, coating)
VALUES (lastval(), 'orange', 6.0, true, 'sugar');

INSERT INTO sweet (name, manufacturer, weight, sugar_content, calories, candy_type) 
VALUES ('Strawberry Jam Jelly', 'Bassetts', 60.0, 68.0, 300.0, 'MARMALADE_CANDY');
INSERT INTO marmalade_candy (id, fruit_base, pectin_percentage, is_gelified, coating)
VALUES (lastval(), 'strawberry', 5.5, true, 'sugar');

-- Create test gifts
INSERT INTO gift (gift_name, max_weight)
VALUES ('New Year Gift Box 1', 5000.0);

INSERT INTO gift (gift_name, max_weight)
VALUES ('Premium Gift Set', 3000.0);

INSERT INTO gift (gift_name, max_weight)
VALUES ('Budget Gift Collection', 2000.0);

-- Add sweets to gifts
INSERT INTO gift_sweets (gift_id, sweet_id)
SELECT 1, id FROM sweet LIMIT 6;

INSERT INTO gift_sweets (gift_id, sweet_id)
SELECT 2, id FROM sweet WHERE candy_type IN ('CHOCOLATE', 'JELLY_CANDY') LIMIT 5;

INSERT INTO gift_sweets (gift_id, sweet_id)
SELECT 3, id FROM sweet WHERE candy_type IN ('HARD_CANDY', 'MARMALADE_CANDY') LIMIT 4;

-- Update sequences
SELECT setval('sweet_id_seq', (SELECT MAX(id) FROM sweet) + 1);
SELECT setval('gift_id_seq', (SELECT MAX(id) FROM gift) + 1);
