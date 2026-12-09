INSERT INTO bebida (nome, tipo, teor_alcoolico, descricao, imagem_url, preco) VALUES
('Pilsen Clássica', 'Cerveja Pilsen', 4.8, 'Leve, dourada e refrescante. A receita da casa, para apreciar com moderação.', '/img/pilsen.jpg', 12.90),
('Weiss de Trigo', 'Cerveja Weiss', 5.2, 'Trigo, notas de banana e cravo, com corpo macio.', '/img/weiss.jpg', 14.90),
('IPA Tropical', 'Cerveja IPA', 6.5, 'Amargor marcante e aroma de frutas tropicais.', '/img/ipa.jpg', 16.90),
('Kombucha Original', 'Kombucha', 0.0, 'Chá fermentado, naturalmente gaseificado e sem álcool.', '/img/kombucha.jpg', 11.50),
('Água Tônica Botânica', 'Água tônica', 0.0, 'Infusão de botânicos com baixo açúcar, sem álcool.', '/img/tonica.jpg', 8.90),
('Cidra de Maçã', 'Cidra', 4.5, 'Maçãs selecionadas, leve e frutada.', '/img/cidra.jpg', 13.90);

INSERT INTO institucional (chave, titulo, texto) VALUES
('destaque', '780 anos de história', 'Há 780 anos a Brassaria Internacional reúne pessoas em torno de boas bebidas. Em 2026 celebramos com um brinde à saúde: com ou sem álcool, aproveite com consciência.'),
('missao', 'Missão', 'Produzir bebidas de excelência que unam a tradição ao sabor brasileiro, incentivando o consumo consciente e o cuidado com a saúde de cada cliente, com ou sem álcool.'),
('visao', 'Visão', 'Ser referência internacional até 2030, reconhecida pela qualidade, pela inovação e pelo compromisso com o bem-estar de quem consome nossos produtos.'),
('valores', 'Valores', 'Qualidade em cada gota|Consumo consciente e responsável|Saúde e bem-estar dos clientes|Respeito às pessoas e ao meio ambiente|Inovação com tradição');

INSERT INTO evento (titulo, descricao, data_evento, imagem_url, data_cadastro) VALUES
('Festival de Inverno', 'Degustação de rótulos sazonais.', '2026-07-15', '/img/ev-inverno.jpg', '2026-05-01 10:00:00'),
('Oktoberfest Brassaria', 'Música, chope, opções sem álcool e comida típica.', '2026-10-10', '/img/ev-oktoberfest.jpg', '2026-08-01 10:00:00'),
('Corrida Brinde à Saúde', 'Corrida de 5 km com hidratação e kombucha na chegada.', '2026-11-20', '/img/ev-corrida.jpg', '2026-10-01 10:00:00'),
('Festa dos 780 Anos', 'Celebração de fim de ano com edição especial e opções zero álcool.', '2026-12-18', '/img/ev-780.jpg', '2026-11-01 10:00:00');
