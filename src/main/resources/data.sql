INSERT INTO bebida (nome, tipo, teor_alcoolico, descricao, imagem_url) VALUES
('Pilsen Clássica', 'Cerveja Pilsen', 4.8, 'Leve, dourada e refrescante. A receita da casa, para apreciar com moderação.', 'https://images.unsplash.com/photo-1608270586620-248524c67de9?auto=format&fit=crop&q=75&w=900&h=700'),
('Weiss de Trigo', 'Cerveja Weiss', 5.2, 'Trigo, notas de banana e cravo, com corpo macio.', 'https://images.unsplash.com/photo-1713474898385-26c268d30a23?auto=format&fit=crop&q=75&w=900&h=700'),
('IPA Tropical', 'Cerveja IPA', 6.5, 'Amargor marcante e aroma de frutas tropicais.', 'https://images.unsplash.com/photo-1659464560849-78cbaa3f206e?auto=format&fit=crop&q=75&w=900&h=700'),
('Kombucha Original', 'Kombucha', 0.0, 'Chá fermentado, naturalmente gaseificado e sem álcool.', 'https://images.unsplash.com/photo-1573812914274-226dc19fbe17?auto=format&fit=crop&q=75&w=900&h=700'),
('Água Tônica Botânica', 'Água tônica', 0.0, 'Infusão de botânicos com baixo açúcar, sem álcool.', 'https://images.unsplash.com/photo-1689599636973-e557d4e7d64a?auto=format&fit=crop&q=75&w=900&h=700'),
('Cidra de Maçã', 'Cidra', 4.5, 'Maçãs selecionadas, leve e frutada.', 'https://images.unsplash.com/photo-1605199910378-edb0c0709ab4?auto=format&fit=crop&q=75&w=900&h=700');

INSERT INTO institucional (chave, titulo, texto) VALUES
('destaque', '780 anos de história', 'Há 780 anos a Brassaria Internacional reúne pessoas em torno de boas bebidas. Em 2026 celebramos com um brinde à saúde: com ou sem álcool, aproveite com consciência.'),
('missao', 'Missão', 'Produzir bebidas de excelência que unam a tradição ao sabor brasileiro, incentivando o consumo consciente e o cuidado com a saúde de cada cliente, com ou sem álcool.'),
('visao', 'Visão', 'Ser referência internacional até 2030, reconhecida pela qualidade, pela inovação e pelo compromisso com o bem-estar de quem consome nossos produtos.'),
('valores', 'Valores', 'Qualidade em cada gota|Consumo consciente e responsável|Saúde e bem-estar dos clientes|Respeito às pessoas e ao meio ambiente|Inovação com tradição');

INSERT INTO evento (titulo, descricao, data_evento, imagem_url, data_cadastro) VALUES
('Festival de Inverno', 'Degustação de rótulos sazonais.', '2026-07-15', 'https://images.unsplash.com/photo-1769767677701-b471aa0ebf43?auto=format&fit=crop&q=75&w=900&h=700', '2026-05-01 10:00:00'),
('Oktoberfest Brassaria', 'Música, chope, opções sem álcool e comida típica.', '2026-10-10', 'https://images.unsplash.com/photo-1777794817617-6baa6eaa4700?auto=format&fit=crop&q=75&w=900&h=700', '2026-08-01 10:00:00'),
('Corrida Brinde à Saúde', 'Corrida de 5 km com hidratação e kombucha na chegada.', '2026-11-20', 'https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=75&w=900&h=700', '2026-10-01 10:00:00'),
('Festa dos 780 Anos', 'Celebração de fim de ano com edição especial e opções zero álcool.', '2026-12-18', 'https://images.unsplash.com/photo-1666282020483-6ebeb210b1c3?auto=format&fit=crop&q=75&w=900&h=700', '2026-11-01 10:00:00');
