-- Dados iniciais: matérias-primas e produtos com nomes variados para facilitar o planejamento e o cálculo.
-- Encoding: UTF-8 (spring.sql.init.encoding=UTF-8).

-- Matérias-primas (ingredientes)
INSERT INTO ingredient (name, stock_quantity) VALUES
('Aço', 180.0000),
('Polietileno', 80.0000),
('Motor elétrico', 25.0000),
('Fio de cobre', 65.0000),
('Chapa de alumínio', 45.0000),
('Parafuso M8', 200.0000),
('Placa de circuito', 30.0000);

-- Produtos (cada um com nome único e preço distinto)
INSERT INTO product (name, price) VALUES
('Módulo básico', 95.0000),
('Kit intermediário', 180.0000),
('Conjunto premium', 320.0000),
('Unidade especial', 145.0000),
('Pacote econômico', 65.0000),
('Sistema completo', 410.0000);

-- Composição: qual matéria-prima e quanto cada produto usa (product_id, ingredient_id, required_quantity)
-- ingredient_id: 1=Aço, 2=Polietileno, 3=Motor, 4=Fio, 5=Alumínio, 6=Parafuso, 7=Placa
INSERT INTO product_composition (product_id, ingredient_id, required_quantity) VALUES
(1, 1, 4.0000),
(1, 2, 2.0000),
(1, 6, 10.0000),
(2, 1, 6.0000),
(2, 3, 1.0000),
(2, 4, 3.0000),
(2, 6, 8.0000),
(3, 1, 10.0000),
(3, 2, 5.0000),
(3, 3, 2.0000),
(3, 4, 4.0000),
(3, 7, 1.0000),
(4, 1, 5.0000),
(4, 5, 3.0000),
(4, 6, 12.0000),
(5, 2, 3.0000),
(5, 4, 2.0000),
(5, 6, 15.0000),
(6, 1, 12.0000),
(6, 2, 6.0000),
(6, 3, 2.0000),
(6, 4, 5.0000),
(6, 5, 4.0000),
(6, 7, 2.0000);
