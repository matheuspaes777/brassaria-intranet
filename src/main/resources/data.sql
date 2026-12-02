INSERT INTO usuario (login, senha) VALUES ('admin', 'admin123');

INSERT INTO bebida (nome, tipo, teor_alcoolico, descricao, imagem_url) VALUES
('Brassaria Pilsen', 'Pilsen', 4.8, 'Leve, dourada e refrescante.', NULL),
('Brassaria IPA', 'IPA', 6.5, 'Amargor marcante e aroma cítrico de lúpulo.', NULL),
('Brassaria Stout', 'Stout', 5.9, 'Escura, notas de café e chocolate.', NULL),
('Brassaria Weiss', 'Weissbier', 5.2, 'Trigo, notas de banana e cravo.', NULL);

INSERT INTO evento (titulo, descricao, data_evento, imagem_url) VALUES
('Festival de Inverno', 'Degustação de rótulos sazonais.', '2026-07-15', NULL),
('Oktoberfest Brassaria', 'Música, chope e comida típica.', '2026-10-10', NULL),
('Visita Guiada à Fábrica', 'Conheça o processo de produção.', '2026-11-20', NULL),
('Lançamento Edição Natal', 'Apresentação da cerveja especial de fim de ano.', '2026-12-18', NULL);
