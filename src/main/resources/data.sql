-- Dados de exemplo do Vastiny (MySQL; tabelas criadas pelo Hibernate a partir das @Entity).
-- COMO USAR: recrie o banco (DROP DATABASE vastiny; CREATE DATABASE vastiny;), suba a aplicação uma vez
-- para as tabelas nascerem, pare e rode este script.
-- LOGIN DE TESTE (todas as contas): admin@vastiny.com / Vastiny123
--   (mariana@vastiny.com e carlos@vastiny.com têm a mesma senha). Só para desenvolvimento.
-- Vendas finalizadas de 22/08/2026 a 25/10/2026 (números 1 a 63). Clientes EMPRESA (ids 2, 4 e 6)
-- pagam o preço de empresa; os demais e as vendas sem cliente, o preço do consumidor.
-- Eduardo Ribeiro (id 1) passou a EMPRESA em 26/10/2026 (planilha UAT); as compras dele são anteriores.
USE vastiny;

-- Tabelas do modelo antigo que não existem mais (só em bancos que vieram da versão anterior).
DROP TABLE IF EXISTS item_carrinho;
DROP TABLE IF EXISTS carrinho;
DROP TABLE IF EXISTS valor_peca;
DROP TABLE IF EXISTS valor_produto;

-- Para limpar e rodar de novo (descomente):
-- SET FOREIGN_KEY_CHECKS = 0;
-- TRUNCATE item_venda; TRUNCATE venda; TRUNCATE sequencia_venda; TRUNCATE movimentacao_estoque;
-- TRUNCATE produto_cadastro; TRUNCATE produto; TRUNCATE categoria;
-- TRUNCATE cliente_versao; TRUNCATE cliente; TRUNCATE usuario;
-- SET FOREIGN_KEY_CHECKS = 1;

-- USUARIO (senha em BCrypt: Vastiny123)
INSERT INTO usuario (id, nome, email, senha, data_cadastro) VALUES
  (1, 'Administrador', 'admin@vastiny.com', '$2a$10$py5DPZeAqyPkSlDhlWi.O.Q1u3VvXfrcYpfzJ.Yo.hiGimD0wyAR.', '2026-08-01 09:00:00'),
  (2, 'Mariana Souza', 'mariana@vastiny.com', '$2a$10$py5DPZeAqyPkSlDhlWi.O.Q1u3VvXfrcYpfzJ.Yo.hiGimD0wyAR.', '2026-08-01 09:10:00'),
  (3, 'Carlos Lima', 'carlos@vastiny.com', '$2a$10$py5DPZeAqyPkSlDhlWi.O.Q1u3VvXfrcYpfzJ.Yo.hiGimD0wyAR.', '2026-08-05 14:30:00');

-- CLIENTE (tipo: PESSOA_FISICA ou EMPRESA)
INSERT INTO cliente (id, nome, telefone, descricao, tipo, data_cadastro) VALUES
  (1, 'Eduardo Ribeiro', '(11) 98765-4321', '', 'EMPRESA', '2026-08-02 09:00:00'),
  (2, 'Auto Peças Silva', '(11) 3456-7890', '', 'EMPRESA', '2026-08-03 09:00:00'),
  (3, 'Fernanda Alves', '(11) 97654-3210', '', 'PESSOA_FISICA', '2026-08-04 09:00:00'),
  (4, 'Oficina do Zé', '(11) 91234-5678', '', 'EMPRESA', '2026-08-05 09:00:00'),
  (5, 'Marcos Pereira', '(21) 99876-5432', '', 'PESSOA_FISICA', '2026-08-06 09:00:00'),
  (6, 'Moto Center Norte', '(11) 2345-6789', '', 'EMPRESA', '2026-08-07 09:00:00'),
  (7, 'Juliana Costa', '(11) 98888-1122', '', 'PESSOA_FISICA', '2026-08-08 09:00:00'),
  (8, 'Roberto Nunes', NULL, '', 'PESSOA_FISICA', '2026-08-09 09:00:00');

-- CLIENTE_VERSAO (uma versão do cadastro de cada cliente; Eduardo Ribeiro tem duas)
INSERT INTO cliente_versao (fk_cliente, nome, telefone, descricao, tipo, data_alteracao) VALUES
  (1, 'Eduardo Ribeiro', '(11) 98765-4321', '', 'PESSOA_FISICA', '2026-08-02'),
  (2, 'Auto Peças Silva', '(11) 3456-7890', '', 'EMPRESA', '2026-08-03'),
  (3, 'Fernanda Alves', '(11) 97654-3210', '', 'PESSOA_FISICA', '2026-08-04'),
  (4, 'Oficina do Zé', '(11) 91234-5678', '', 'EMPRESA', '2026-08-05'),
  (5, 'Marcos Pereira', '(21) 99876-5432', '', 'PESSOA_FISICA', '2026-08-06'),
  (6, 'Moto Center Norte', '(11) 2345-6789', '', 'EMPRESA', '2026-08-07'),
  (7, 'Juliana Costa', '(11) 98888-1122', '', 'PESSOA_FISICA', '2026-08-08'),
  (8, 'Roberto Nunes', NULL, '', 'PESSOA_FISICA', '2026-08-09'),
  (1, 'Eduardo Ribeiro', '(11) 98765-4321', '', 'EMPRESA', '2026-10-26');

-- CATEGORIA (nivel_*: >= bom é Bom, >= médio é Médio, >= ruim é Ruim, abaixo é Crítico)
INSERT INTO categoria (id, nome, nivel_critico, nivel_ruim, nivel_medio, nivel_bom, data_cadastro, data_alteracao) VALUES
  (1, 'Chicotes', 0, 6, 15, 30, '2026-08-01 09:00:00', '2026-08-01 09:00:00'),
  (2, 'Soquetes', 0, 8, 20, 40, '2026-08-01 09:00:00', '2026-08-01 09:00:00'),
  (3, 'Lâmpadas', 0, 6, 15, 30, '2026-08-01 09:00:00', '2026-08-01 09:00:00'),
  (4, 'Acessórios', 0, 5, 12, 25, '2026-08-01 09:00:00', '2026-08-01 09:00:00'),
  (5, 'Buzinas', 0, 4, 10, 20, '2026-08-01 09:00:00', '2026-08-01 09:00:00');

-- PRODUTO (faixa_*: faixa própria; NULL = usa a da categoria. Produtos 3 e 20 têm faixa própria)
INSERT INTO produto (id, descricao, foto, qtd_estoque, codigo1, codigo2, codigo3, codigo4, fk_categoria, valor_compra, preco_empresa, preco_consumidor, ativo, faixa_bom, faixa_medio, faixa_ruim, faixa_critico, data_cadastro) VALUES
  (1, 'Soquete Lâmpada H7', NULL, 50, 'SQ-001', NULL, NULL, NULL, 2, 6.50, 10.10, 12.50, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (2, 'Soquete Lâmpada H4', NULL, 9, 'SQ-002', NULL, NULL, NULL, 2, 7.00, 11.14, 13.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (3, 'Soquete Pingo T10 Universal', NULL, 60, 'SQ-003', 'SQ-003-B', NULL, NULL, 2, 1.20, 3.87, 5.65, 1, 80, 50, 20, 0, '2026-08-01 10:00:00'),
  (4, 'Soquete Lâmpada H1', NULL, 22, 'SQ-004', NULL, NULL, NULL, 2, 6.00, 9.54, 11.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (5, 'Lâmpada H4 Super Branca 55W', NULL, 34, 'LP-001', NULL, NULL, NULL, 3, 9.00, 15.54, 19.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (6, 'Lâmpada Pingo LED T10 Branca (par)', NULL, 18, 'LP-002', 'LP-002-B', NULL, NULL, 3, 7.50, 11.94, 14.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (7, 'Lâmpada LED H7 6000K', NULL, 5, 'LP-003', NULL, NULL, NULL, 3, 28.00, 41.14, 49.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (8, 'Lâmpada Farol Xenon D2S', NULL, 12, 'LP-004', NULL, NULL, NULL, 3, 35.00, 52.94, 64.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (9, 'Chicote Elétrico Farol H4', NULL, 36, 'CH-001', 'CH-001-B', NULL, NULL, 1, 14.00, 23.54, 29.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (10, 'Chicote Relé 4 Pinos 40A', NULL, 20, 'CH-002', NULL, NULL, NULL, 1, 11.00, 19.34, 24.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (11, 'Chicote Buzina Universal', NULL, 3, 'CH-003', NULL, NULL, NULL, 1, 9.50, 16.94, 21.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (12, 'Chicote Bateria 25mm', NULL, 8, 'CH-004', 'CH-004-B', NULL, NULL, 1, 18.00, 29.94, 37.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (13, 'Fusível Lâmina Kit 10un', NULL, 45, 'AC-001', NULL, NULL, NULL, 4, 3.80, 7.46, 9.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (14, 'Fita Isolante Automotiva', NULL, 28, 'AC-002', NULL, NULL, NULL, 4, 2.10, 4.38, 5.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (15, 'Relé Auxiliar 12V 40A', NULL, 14, 'AC-003', 'AC-003-B', NULL, NULL, 4, 8.20, 13.42, 16.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (16, 'Terminal Olhal Kit 50un', NULL, 2, 'AC-004', NULL, NULL, NULL, 4, 5.50, 10.54, 13.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (17, 'Buzina Caracol 12V', NULL, 24, 'BZ-001', NULL, NULL, NULL, 5, 13.00, 21.94, 27.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (18, 'Buzina Eletrônica Dupla', NULL, 11, 'BZ-002', 'BZ-002-B', NULL, NULL, 5, 19.00, 31.54, 39.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (19, 'Buzina Moto 12V', NULL, 7, 'BZ-003', NULL, NULL, NULL, 5, 6.80, 12.26, 15.90, 1, NULL, NULL, NULL, NULL, '2026-08-01 10:00:00'),
  (20, 'Buzina Ar Pneumática', NULL, 1, 'BZ-004', NULL, NULL, NULL, 5, 45.00, 71.94, 89.90, 1, 3, 2, 1, 0, '2026-08-01 10:00:00');

-- PRODUTO_CADASTRO (aba "Cadastro de Produtos": valor = preço consumidor; lucro = consumidor - compra; lucro_empresa = empresa - compra)
INSERT INTO produto_cadastro (id, produto_id, nome, categoria, quantidade_inicial, valor, lucro, lucro_empresa, data) VALUES
  (1, 1, 'Soquete Lâmpada H7', 'Soquetes', 50, 12.50, 6.00, 3.60, '2026-08-01'),
  (2, 2, 'Soquete Lâmpada H4', 'Soquetes', 9, 13.90, 6.90, 4.14, '2026-08-01'),
  (3, 3, 'Soquete Pingo T10 Universal', 'Soquetes', 60, 5.65, 4.45, 2.67, '2026-08-01'),
  (4, 4, 'Soquete Lâmpada H1', 'Soquetes', 22, 11.90, 5.90, 3.54, '2026-08-01'),
  (5, 5, 'Lâmpada H4 Super Branca 55W', 'Lâmpadas', 34, 19.90, 10.90, 6.54, '2026-08-01'),
  (6, 6, 'Lâmpada Pingo LED T10 Branca (par)', 'Lâmpadas', 18, 14.90, 7.40, 4.44, '2026-08-01'),
  (7, 7, 'Lâmpada LED H7 6000K', 'Lâmpadas', 5, 49.90, 21.90, 13.14, '2026-08-01'),
  (8, 8, 'Lâmpada Farol Xenon D2S', 'Lâmpadas', 12, 64.90, 29.90, 17.94, '2026-08-01'),
  (9, 9, 'Chicote Elétrico Farol H4', 'Chicotes', 36, 29.90, 15.90, 9.54, '2026-08-01'),
  (10, 10, 'Chicote Relé 4 Pinos 40A', 'Chicotes', 20, 24.90, 13.90, 8.34, '2026-08-01'),
  (11, 11, 'Chicote Buzina Universal', 'Chicotes', 3, 21.90, 12.40, 7.44, '2026-08-01'),
  (12, 12, 'Chicote Bateria 25mm', 'Chicotes', 8, 37.90, 19.90, 11.94, '2026-08-01'),
  (13, 13, 'Fusível Lâmina Kit 10un', 'Acessórios', 45, 9.90, 6.10, 3.66, '2026-08-01'),
  (14, 14, 'Fita Isolante Automotiva', 'Acessórios', 28, 5.90, 3.80, 2.28, '2026-08-01'),
  (15, 15, 'Relé Auxiliar 12V 40A', 'Acessórios', 14, 16.90, 8.70, 5.22, '2026-08-01'),
  (16, 16, 'Terminal Olhal Kit 50un', 'Acessórios', 2, 13.90, 8.40, 5.04, '2026-08-01'),
  (17, 17, 'Buzina Caracol 12V', 'Buzinas', 24, 27.90, 14.90, 8.94, '2026-08-01'),
  (18, 18, 'Buzina Eletrônica Dupla', 'Buzinas', 11, 39.90, 20.90, 12.54, '2026-08-01'),
  (19, 19, 'Buzina Moto 12V', 'Buzinas', 7, 15.90, 9.10, 5.46, '2026-08-01'),
  (20, 20, 'Buzina Ar Pneumática', 'Buzinas', 1, 89.90, 44.90, 26.94, '2026-08-01');

-- VENDA (os totais não são colunas: o back soma os itens)
INSERT INTO venda (id, numero_venda, status, data_criacao, data_finalizacao, fk_cliente, cliente_nome, fk_usuario) VALUES
  (1, 1, 'FINALIZADA', '2026-08-22 11:14:08', '2026-08-22 11:14:08', NULL, NULL, 1),
  (2, 2, 'FINALIZADA', '2026-08-23 09:43:47', '2026-08-23 09:43:47', NULL, NULL, 1),
  (3, 3, 'FINALIZADA', '2026-08-24 08:01:05', '2026-08-24 08:01:05', 5, 'Marcos Pereira', 1),
  (4, 4, 'FINALIZADA', '2026-08-24 09:37:27', '2026-08-24 09:37:27', NULL, NULL, 2),
  (5, 5, 'FINALIZADA', '2026-08-25 11:32:38', '2026-08-25 11:32:38', 6, 'Moto Center Norte', 1),
  (6, 6, 'FINALIZADA', '2026-08-27 11:45:41', '2026-08-27 11:45:41', 5, 'Marcos Pereira', 2),
  (7, 7, 'FINALIZADA', '2026-08-27 16:26:14', '2026-08-27 16:26:14', NULL, NULL, 1),
  (8, 8, 'FINALIZADA', '2026-08-28 17:17:51', '2026-08-28 17:17:51', 1, 'Eduardo Ribeiro', 1),
  (9, 9, 'FINALIZADA', '2026-08-31 13:17:09', '2026-08-31 13:17:09', 2, 'Auto Peças Silva', 2),
  (10, 10, 'FINALIZADA', '2026-09-01 13:06:05', '2026-09-01 13:06:05', 1, 'Eduardo Ribeiro', 2),
  (11, 11, 'FINALIZADA', '2026-09-02 09:22:54', '2026-09-02 09:22:54', 3, 'Fernanda Alves', 1),
  (12, 12, 'FINALIZADA', '2026-09-02 17:30:00', '2026-09-02 17:30:00', 2, 'Auto Peças Silva', 2),
  (13, 13, 'FINALIZADA', '2026-09-03 10:15:00', '2026-09-03 10:15:00', 7, 'Juliana Costa', 2),
  (14, 14, 'FINALIZADA', '2026-09-03 17:16:51', '2026-09-03 17:16:51', NULL, NULL, 3),
  (15, 15, 'FINALIZADA', '2026-09-05 16:07:59', '2026-09-05 16:07:59', 8, 'Roberto Nunes', 1),
  (16, 16, 'FINALIZADA', '2026-09-08 12:53:40', '2026-09-08 12:53:40', 1, 'Eduardo Ribeiro', 1),
  (17, 17, 'FINALIZADA', '2026-09-08 17:56:55', '2026-09-08 17:56:55', 3, 'Fernanda Alves', 2),
  (18, 18, 'FINALIZADA', '2026-09-09 17:12:45', '2026-09-09 17:12:45', 3, 'Fernanda Alves', 3),
  (19, 19, 'FINALIZADA', '2026-09-12 12:05:54', '2026-09-12 12:05:54', 5, 'Marcos Pereira', 2),
  (20, 20, 'FINALIZADA', '2026-09-15 12:29:40', '2026-09-15 12:29:40', 3, 'Fernanda Alves', 2),
  (21, 21, 'FINALIZADA', '2026-09-16 10:23:22', '2026-09-16 10:23:22', 1, 'Eduardo Ribeiro', 1),
  (22, 22, 'FINALIZADA', '2026-09-17 18:17:44', '2026-09-17 18:17:44', 1, 'Eduardo Ribeiro', 3),
  (23, 23, 'FINALIZADA', '2026-09-19 11:10:29', '2026-09-19 11:10:29', 5, 'Marcos Pereira', 1),
  (24, 24, 'FINALIZADA', '2026-09-19 18:10:34', '2026-09-19 18:10:34', 7, 'Juliana Costa', 3),
  (25, 25, 'FINALIZADA', '2026-09-21 18:44:35', '2026-09-21 18:44:35', NULL, NULL, 1),
  (26, 26, 'FINALIZADA', '2026-09-22 18:20:53', '2026-09-22 18:20:53', 8, 'Roberto Nunes', 1),
  (27, 27, 'FINALIZADA', '2026-09-24 08:51:20', '2026-09-24 08:51:20', NULL, NULL, 3),
  (28, 28, 'FINALIZADA', '2026-09-25 12:04:13', '2026-09-25 12:04:13', 1, 'Eduardo Ribeiro', 3),
  (29, 29, 'FINALIZADA', '2026-09-26 13:13:41', '2026-09-26 13:13:41', 2, 'Auto Peças Silva', 3),
  (30, 30, 'FINALIZADA', '2026-09-26 15:25:56', '2026-09-26 15:25:56', 8, 'Roberto Nunes', 1),
  (31, 31, 'FINALIZADA', '2026-09-27 15:09:16', '2026-09-27 15:09:16', 2, 'Auto Peças Silva', 3),
  (32, 32, 'FINALIZADA', '2026-09-28 11:47:35', '2026-09-28 11:47:35', 8, 'Roberto Nunes', 1),
  (33, 33, 'FINALIZADA', '2026-09-29 12:47:37', '2026-09-29 12:47:37', NULL, NULL, 2),
  (34, 34, 'FINALIZADA', '2026-09-29 14:57:37', '2026-09-29 14:57:37', 1, 'Eduardo Ribeiro', 2),
  (35, 35, 'FINALIZADA', '2026-09-30 13:14:08', '2026-09-30 13:14:08', 2, 'Auto Peças Silva', 1),
  (36, 36, 'FINALIZADA', '2026-10-01 08:55:07', '2026-10-01 08:55:07', 6, 'Moto Center Norte', 3),
  (37, 37, 'FINALIZADA', '2026-10-01 15:05:48', '2026-10-01 15:05:48', 7, 'Juliana Costa', 1),
  (38, 38, 'FINALIZADA', '2026-10-02 18:10:50', '2026-10-02 18:10:50', 5, 'Marcos Pereira', 2),
  (39, 39, 'FINALIZADA', '2026-10-03 17:04:24', '2026-10-03 17:04:24', 3, 'Fernanda Alves', 2),
  (40, 40, 'FINALIZADA', '2026-10-05 15:33:16', '2026-10-05 15:33:16', 5, 'Marcos Pereira', 3),
  (41, 41, 'FINALIZADA', '2026-10-05 16:55:00', '2026-10-05 16:55:00', 2, 'Auto Peças Silva', 3),
  (42, 42, 'FINALIZADA', '2026-10-07 12:49:41', '2026-10-07 12:49:41', 5, 'Marcos Pereira', 2),
  (43, 43, 'FINALIZADA', '2026-10-07 13:07:18', '2026-10-07 13:07:18', 6, 'Moto Center Norte', 1),
  (44, 44, 'FINALIZADA', '2026-10-08 10:29:00', '2026-10-08 10:29:00', 3, 'Fernanda Alves', 2),
  (45, 45, 'FINALIZADA', '2026-10-09 16:48:11', '2026-10-09 16:48:11', 5, 'Marcos Pereira', 3),
  (46, 46, 'FINALIZADA', '2026-10-10 09:55:40', '2026-10-10 09:55:40', 8, 'Roberto Nunes', 2),
  (47, 47, 'FINALIZADA', '2026-10-10 12:53:40', '2026-10-10 12:53:40', NULL, NULL, 3),
  (48, 48, 'FINALIZADA', '2026-10-11 17:12:09', '2026-10-11 17:12:09', 6, 'Moto Center Norte', 3),
  (49, 49, 'FINALIZADA', '2026-10-12 10:34:49', '2026-10-12 10:34:49', 6, 'Moto Center Norte', 3),
  (50, 50, 'FINALIZADA', '2026-10-13 08:38:20', '2026-10-13 08:38:20', 2, 'Auto Peças Silva', 3),
  (51, 51, 'FINALIZADA', '2026-10-13 15:01:07', '2026-10-13 15:01:07', NULL, NULL, 3),
  (52, 52, 'FINALIZADA', '2026-10-14 12:15:03', '2026-10-14 12:15:03', 4, 'Oficina do Zé', 1),
  (53, 53, 'FINALIZADA', '2026-10-15 17:05:05', '2026-10-15 17:05:05', 3, 'Fernanda Alves', 2),
  (54, 54, 'FINALIZADA', '2026-10-16 09:48:34', '2026-10-16 09:48:34', 6, 'Moto Center Norte', 2),
  (55, 55, 'FINALIZADA', '2026-10-17 10:42:30', '2026-10-17 10:42:30', 1, 'Eduardo Ribeiro', 2),
  (56, 56, 'FINALIZADA', '2026-10-18 10:16:33', '2026-10-18 10:16:33', 8, 'Roberto Nunes', 2),
  (57, 57, 'FINALIZADA', '2026-10-19 14:13:59', '2026-10-19 14:13:59', 1, 'Eduardo Ribeiro', 2),
  (58, 58, 'FINALIZADA', '2026-10-19 16:48:46', '2026-10-19 16:48:46', 8, 'Roberto Nunes', 3),
  (59, 59, 'FINALIZADA', '2026-10-20 12:25:42', '2026-10-20 12:25:42', 6, 'Moto Center Norte', 3),
  (60, 60, 'FINALIZADA', '2026-10-21 15:57:33', '2026-10-21 15:57:33', 4, 'Oficina do Zé', 1),
  (61, 61, 'FINALIZADA', '2026-10-22 09:15:14', '2026-10-22 09:15:14', 4, 'Oficina do Zé', 1),
  (62, 62, 'FINALIZADA', '2026-10-24 08:37:35', '2026-10-24 08:37:35', 2, 'Auto Peças Silva', 1),
  (63, 63, 'FINALIZADA', '2026-10-25 16:40:00', '2026-10-25 16:40:00', 6, 'Moto Center Norte', 2);

-- ITEM_VENDA (preço, custo, tipo de preço, código, nome e categoria da época; itens 6 e 60 com desconto)
INSERT INTO item_venda (id, fk_venda, fk_produto, codigo, nome, categoria_id, categoria_nome, quantidade, tipo_preco, preco_unitario, custo_unitario, desconto) VALUES
  (1, 1, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 4, 'PESSOA_FISICA', 5.65, 1.20, 0.00),
  (2, 2, 15, 'AC-003', 'Relé Auxiliar 12V 40A', 4, 'Acessórios', 6, 'PESSOA_FISICA', 16.90, 8.20, 0.00),
  (3, 3, 17, 'BZ-001', 'Buzina Caracol 12V', 5, 'Buzinas', 1, 'PESSOA_FISICA', 27.90, 13.00, 0.00),
  (4, 3, 6, 'LP-002', 'Lâmpada Pingo LED T10 Branca (par)', 3, 'Lâmpadas', 4, 'PESSOA_FISICA', 14.90, 7.50, 0.00),
  (5, 3, 1, 'SQ-001', 'Soquete Lâmpada H7', 2, 'Soquetes', 3, 'PESSOA_FISICA', 12.50, 6.50, 0.00),
  (6, 4, 8, 'LP-004', 'Lâmpada Farol Xenon D2S', 3, 'Lâmpadas', 6, 'PESSOA_FISICA', 64.90, 35.00, 10.00),
  (7, 5, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 2, 'EMPRESA', 3.87, 1.20, 0.00),
  (8, 6, 10, 'CH-002', 'Chicote Relé 4 Pinos 40A', 1, 'Chicotes', 4, 'PESSOA_FISICA', 24.90, 11.00, 0.00),
  (9, 6, 4, 'SQ-004', 'Soquete Lâmpada H1', 2, 'Soquetes', 4, 'PESSOA_FISICA', 11.90, 6.00, 0.00),
  (10, 7, 9, 'CH-001', 'Chicote Elétrico Farol H4', 1, 'Chicotes', 2, 'PESSOA_FISICA', 29.90, 14.00, 0.00),
  (11, 8, 1, 'SQ-001', 'Soquete Lâmpada H7', 2, 'Soquetes', 2, 'PESSOA_FISICA', 12.50, 6.50, 0.00),
  (12, 9, 6, 'LP-002', 'Lâmpada Pingo LED T10 Branca (par)', 3, 'Lâmpadas', 1, 'EMPRESA', 11.94, 7.50, 0.00),
  (13, 10, 17, 'BZ-001', 'Buzina Caracol 12V', 5, 'Buzinas', 1, 'PESSOA_FISICA', 27.90, 13.00, 0.00),
  (14, 10, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 1, 'PESSOA_FISICA', 5.65, 1.20, 0.00),
  (15, 10, 13, 'AC-001', 'Fusível Lâmina Kit 10un', 4, 'Acessórios', 6, 'PESSOA_FISICA', 9.90, 3.80, 0.00),
  (16, 11, 1, 'SQ-001', 'Soquete Lâmpada H7', 2, 'Soquetes', 2, 'PESSOA_FISICA', 12.50, 6.50, 0.00),
  (17, 11, 10, 'CH-002', 'Chicote Relé 4 Pinos 40A', 1, 'Chicotes', 1, 'PESSOA_FISICA', 24.90, 11.00, 0.00),
  (18, 12, 20, 'BZ-004', 'Buzina Ar Pneumática', 5, 'Buzinas', 2, 'EMPRESA', 71.94, 45.00, 0.00),
  (19, 13, 2, 'SQ-002', 'Soquete Lâmpada H4', 2, 'Soquetes', 6, 'PESSOA_FISICA', 13.90, 7.00, 0.00),
  (20, 13, 4, 'SQ-004', 'Soquete Lâmpada H1', 2, 'Soquetes', 3, 'PESSOA_FISICA', 11.90, 6.00, 0.00),
  (21, 14, 1, 'SQ-001', 'Soquete Lâmpada H7', 2, 'Soquetes', 1, 'PESSOA_FISICA', 12.50, 6.50, 0.00),
  (22, 14, 6, 'LP-002', 'Lâmpada Pingo LED T10 Branca (par)', 3, 'Lâmpadas', 3, 'PESSOA_FISICA', 14.90, 7.50, 0.00),
  (23, 15, 16, 'AC-004', 'Terminal Olhal Kit 50un', 4, 'Acessórios', 3, 'PESSOA_FISICA', 13.90, 5.50, 0.00),
  (24, 15, 10, 'CH-002', 'Chicote Relé 4 Pinos 40A', 1, 'Chicotes', 1, 'PESSOA_FISICA', 24.90, 11.00, 0.00),
  (25, 15, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 1, 'PESSOA_FISICA', 5.65, 1.20, 0.00),
  (26, 15, 5, 'LP-001', 'Lâmpada H4 Super Branca 55W', 3, 'Lâmpadas', 3, 'PESSOA_FISICA', 19.90, 9.00, 0.00),
  (27, 16, 14, 'AC-002', 'Fita Isolante Automotiva', 4, 'Acessórios', 4, 'PESSOA_FISICA', 5.90, 2.10, 0.00),
  (28, 17, 18, 'BZ-002', 'Buzina Eletrônica Dupla', 5, 'Buzinas', 3, 'PESSOA_FISICA', 39.90, 19.00, 0.00),
  (29, 18, 17, 'BZ-001', 'Buzina Caracol 12V', 5, 'Buzinas', 3, 'PESSOA_FISICA', 27.90, 13.00, 0.00),
  (30, 18, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 3, 'PESSOA_FISICA', 5.65, 1.20, 0.00),
  (31, 19, 17, 'BZ-001', 'Buzina Caracol 12V', 5, 'Buzinas', 2, 'PESSOA_FISICA', 27.90, 13.00, 0.00),
  (32, 20, 17, 'BZ-001', 'Buzina Caracol 12V', 5, 'Buzinas', 2, 'PESSOA_FISICA', 27.90, 13.00, 0.00),
  (33, 20, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 2, 'PESSOA_FISICA', 5.65, 1.20, 0.00),
  (34, 21, 14, 'AC-002', 'Fita Isolante Automotiva', 4, 'Acessórios', 1, 'PESSOA_FISICA', 5.90, 2.10, 0.00),
  (35, 22, 13, 'AC-001', 'Fusível Lâmina Kit 10un', 4, 'Acessórios', 1, 'PESSOA_FISICA', 9.90, 3.80, 0.00),
  (36, 23, 5, 'LP-001', 'Lâmpada H4 Super Branca 55W', 3, 'Lâmpadas', 1, 'PESSOA_FISICA', 19.90, 9.00, 0.00),
  (37, 24, 8, 'LP-004', 'Lâmpada Farol Xenon D2S', 3, 'Lâmpadas', 4, 'PESSOA_FISICA', 64.90, 35.00, 0.00),
  (38, 24, 19, 'BZ-003', 'Buzina Moto 12V', 5, 'Buzinas', 6, 'PESSOA_FISICA', 15.90, 6.80, 0.00),
  (39, 24, 13, 'AC-001', 'Fusível Lâmina Kit 10un', 4, 'Acessórios', 3, 'PESSOA_FISICA', 9.90, 3.80, 0.00),
  (40, 24, 6, 'LP-002', 'Lâmpada Pingo LED T10 Branca (par)', 3, 'Lâmpadas', 2, 'PESSOA_FISICA', 14.90, 7.50, 0.00),
  (41, 25, 6, 'LP-002', 'Lâmpada Pingo LED T10 Branca (par)', 3, 'Lâmpadas', 1, 'PESSOA_FISICA', 14.90, 7.50, 0.00),
  (42, 26, 1, 'SQ-001', 'Soquete Lâmpada H7', 2, 'Soquetes', 2, 'PESSOA_FISICA', 12.50, 6.50, 0.00),
  (43, 26, 6, 'LP-002', 'Lâmpada Pingo LED T10 Branca (par)', 3, 'Lâmpadas', 1, 'PESSOA_FISICA', 14.90, 7.50, 0.00),
  (44, 27, 13, 'AC-001', 'Fusível Lâmina Kit 10un', 4, 'Acessórios', 6, 'PESSOA_FISICA', 9.90, 3.80, 0.00),
  (45, 27, 6, 'LP-002', 'Lâmpada Pingo LED T10 Branca (par)', 3, 'Lâmpadas', 1, 'PESSOA_FISICA', 14.90, 7.50, 0.00),
  (46, 28, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 2, 'PESSOA_FISICA', 5.65, 1.20, 0.00),
  (47, 28, 11, 'CH-003', 'Chicote Buzina Universal', 1, 'Chicotes', 6, 'PESSOA_FISICA', 21.90, 9.50, 0.00),
  (48, 29, 1, 'SQ-001', 'Soquete Lâmpada H7', 2, 'Soquetes', 4, 'EMPRESA', 10.10, 6.50, 0.00),
  (49, 29, 9, 'CH-001', 'Chicote Elétrico Farol H4', 1, 'Chicotes', 2, 'EMPRESA', 23.54, 14.00, 0.00),
  (50, 30, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 4, 'PESSOA_FISICA', 5.65, 1.20, 0.00),
  (51, 31, 11, 'CH-003', 'Chicote Buzina Universal', 1, 'Chicotes', 3, 'EMPRESA', 16.94, 9.50, 0.00),
  (52, 32, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 6, 'PESSOA_FISICA', 5.65, 1.20, 0.00),
  (53, 32, 6, 'LP-002', 'Lâmpada Pingo LED T10 Branca (par)', 3, 'Lâmpadas', 6, 'PESSOA_FISICA', 14.90, 7.50, 0.00),
  (54, 33, 2, 'SQ-002', 'Soquete Lâmpada H4', 2, 'Soquetes', 4, 'PESSOA_FISICA', 13.90, 7.00, 0.00),
  (55, 34, 9, 'CH-001', 'Chicote Elétrico Farol H4', 1, 'Chicotes', 1, 'PESSOA_FISICA', 29.90, 14.00, 0.00),
  (56, 34, 14, 'AC-002', 'Fita Isolante Automotiva', 4, 'Acessórios', 1, 'PESSOA_FISICA', 5.90, 2.10, 0.00),
  (57, 34, 15, 'AC-003', 'Relé Auxiliar 12V 40A', 4, 'Acessórios', 6, 'PESSOA_FISICA', 16.90, 8.20, 0.00),
  (58, 35, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 2, 'EMPRESA', 3.87, 1.20, 0.00),
  (59, 35, 4, 'SQ-004', 'Soquete Lâmpada H1', 2, 'Soquetes', 6, 'EMPRESA', 9.54, 6.00, 0.00),
  (60, 36, 8, 'LP-004', 'Lâmpada Farol Xenon D2S', 3, 'Lâmpadas', 6, 'EMPRESA', 52.94, 35.00, 5.00),
  (61, 36, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 1, 'EMPRESA', 3.87, 1.20, 0.00),
  (62, 36, 6, 'LP-002', 'Lâmpada Pingo LED T10 Branca (par)', 3, 'Lâmpadas', 6, 'EMPRESA', 11.94, 7.50, 0.00),
  (63, 37, 11, 'CH-003', 'Chicote Buzina Universal', 1, 'Chicotes', 2, 'PESSOA_FISICA', 21.90, 9.50, 0.00),
  (64, 38, 1, 'SQ-001', 'Soquete Lâmpada H7', 2, 'Soquetes', 4, 'PESSOA_FISICA', 12.50, 6.50, 0.00),
  (65, 39, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 6, 'PESSOA_FISICA', 5.65, 1.20, 0.00),
  (66, 39, 6, 'LP-002', 'Lâmpada Pingo LED T10 Branca (par)', 3, 'Lâmpadas', 2, 'PESSOA_FISICA', 14.90, 7.50, 0.00),
  (67, 40, 9, 'CH-001', 'Chicote Elétrico Farol H4', 1, 'Chicotes', 1, 'PESSOA_FISICA', 29.90, 14.00, 0.00),
  (68, 40, 19, 'BZ-003', 'Buzina Moto 12V', 5, 'Buzinas', 1, 'PESSOA_FISICA', 15.90, 6.80, 0.00),
  (69, 40, 13, 'AC-001', 'Fusível Lâmina Kit 10un', 4, 'Acessórios', 2, 'PESSOA_FISICA', 9.90, 3.80, 0.00),
  (70, 41, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 2, 'EMPRESA', 3.87, 1.20, 0.00),
  (71, 41, 14, 'AC-002', 'Fita Isolante Automotiva', 4, 'Acessórios', 4, 'EMPRESA', 4.38, 2.10, 0.00),
  (72, 42, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 1, 'PESSOA_FISICA', 5.65, 1.20, 0.00),
  (73, 42, 19, 'BZ-003', 'Buzina Moto 12V', 5, 'Buzinas', 2, 'PESSOA_FISICA', 15.90, 6.80, 0.00),
  (74, 42, 15, 'AC-003', 'Relé Auxiliar 12V 40A', 4, 'Acessórios', 1, 'PESSOA_FISICA', 16.90, 8.20, 0.00),
  (75, 43, 18, 'BZ-002', 'Buzina Eletrônica Dupla', 5, 'Buzinas', 4, 'EMPRESA', 31.54, 19.00, 0.00),
  (76, 43, 4, 'SQ-004', 'Soquete Lâmpada H1', 2, 'Soquetes', 4, 'EMPRESA', 9.54, 6.00, 0.00),
  (77, 43, 13, 'AC-001', 'Fusível Lâmina Kit 10un', 4, 'Acessórios', 4, 'EMPRESA', 7.46, 3.80, 0.00),
  (78, 44, 17, 'BZ-001', 'Buzina Caracol 12V', 5, 'Buzinas', 2, 'PESSOA_FISICA', 27.90, 13.00, 0.00),
  (79, 44, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 3, 'PESSOA_FISICA', 5.65, 1.20, 0.00),
  (80, 45, 4, 'SQ-004', 'Soquete Lâmpada H1', 2, 'Soquetes', 2, 'PESSOA_FISICA', 11.90, 6.00, 0.00),
  (81, 46, 9, 'CH-001', 'Chicote Elétrico Farol H4', 1, 'Chicotes', 2, 'PESSOA_FISICA', 29.90, 14.00, 0.00),
  (82, 46, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 4, 'PESSOA_FISICA', 5.65, 1.20, 0.00),
  (83, 46, 6, 'LP-002', 'Lâmpada Pingo LED T10 Branca (par)', 3, 'Lâmpadas', 2, 'PESSOA_FISICA', 14.90, 7.50, 0.00),
  (84, 47, 14, 'AC-002', 'Fita Isolante Automotiva', 4, 'Acessórios', 2, 'PESSOA_FISICA', 5.90, 2.10, 0.00),
  (85, 48, 6, 'LP-002', 'Lâmpada Pingo LED T10 Branca (par)', 3, 'Lâmpadas', 1, 'EMPRESA', 11.94, 7.50, 0.00),
  (86, 49, 17, 'BZ-001', 'Buzina Caracol 12V', 5, 'Buzinas', 1, 'EMPRESA', 21.94, 13.00, 0.00),
  (87, 49, 10, 'CH-002', 'Chicote Relé 4 Pinos 40A', 1, 'Chicotes', 3, 'EMPRESA', 19.34, 11.00, 0.00),
  (88, 49, 9, 'CH-001', 'Chicote Elétrico Farol H4', 1, 'Chicotes', 2, 'EMPRESA', 23.54, 14.00, 0.00),
  (89, 50, 6, 'LP-002', 'Lâmpada Pingo LED T10 Branca (par)', 3, 'Lâmpadas', 4, 'EMPRESA', 11.94, 7.50, 0.00),
  (90, 51, 18, 'BZ-002', 'Buzina Eletrônica Dupla', 5, 'Buzinas', 1, 'PESSOA_FISICA', 39.90, 19.00, 0.00),
  (91, 51, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 4, 'PESSOA_FISICA', 5.65, 1.20, 0.00),
  (92, 52, 1, 'SQ-001', 'Soquete Lâmpada H7', 2, 'Soquetes', 1, 'EMPRESA', 10.10, 6.50, 0.00),
  (93, 53, 9, 'CH-001', 'Chicote Elétrico Farol H4', 1, 'Chicotes', 4, 'PESSOA_FISICA', 29.90, 14.00, 0.00),
  (94, 53, 3, 'SQ-003', 'Soquete Pingo T10 Universal', 2, 'Soquetes', 3, 'PESSOA_FISICA', 5.65, 1.20, 0.00),
  (95, 53, 12, 'CH-004', 'Chicote Bateria 25mm', 1, 'Chicotes', 1, 'PESSOA_FISICA', 37.90, 18.00, 0.00),
  (96, 54, 17, 'BZ-001', 'Buzina Caracol 12V', 5, 'Buzinas', 1, 'EMPRESA', 21.94, 13.00, 0.00),
  (97, 54, 6, 'LP-002', 'Lâmpada Pingo LED T10 Branca (par)', 3, 'Lâmpadas', 6, 'EMPRESA', 11.94, 7.50, 0.00),
  (98, 55, 1, 'SQ-001', 'Soquete Lâmpada H7', 2, 'Soquetes', 4, 'PESSOA_FISICA', 12.50, 6.50, 0.00),
  (99, 56, 13, 'AC-001', 'Fusível Lâmina Kit 10un', 4, 'Acessórios', 6, 'PESSOA_FISICA', 9.90, 3.80, 0.00),
  (100, 57, 8, 'LP-004', 'Lâmpada Farol Xenon D2S', 3, 'Lâmpadas', 4, 'PESSOA_FISICA', 64.90, 35.00, 0.00),
  (101, 58, 9, 'CH-001', 'Chicote Elétrico Farol H4', 1, 'Chicotes', 6, 'PESSOA_FISICA', 29.90, 14.00, 0.00),
  (102, 58, 5, 'LP-001', 'Lâmpada H4 Super Branca 55W', 3, 'Lâmpadas', 4, 'PESSOA_FISICA', 19.90, 9.00, 0.00),
  (103, 58, 7, 'LP-003', 'Lâmpada LED H7 6000K', 3, 'Lâmpadas', 3, 'PESSOA_FISICA', 49.90, 28.00, 0.00),
  (104, 59, 4, 'SQ-004', 'Soquete Lâmpada H1', 2, 'Soquetes', 2, 'EMPRESA', 9.54, 6.00, 0.00),
  (105, 59, 15, 'AC-003', 'Relé Auxiliar 12V 40A', 4, 'Acessórios', 2, 'EMPRESA', 13.42, 8.20, 0.00),
  (106, 60, 10, 'CH-002', 'Chicote Relé 4 Pinos 40A', 1, 'Chicotes', 2, 'EMPRESA', 19.34, 11.00, 0.00),
  (107, 60, 6, 'LP-002', 'Lâmpada Pingo LED T10 Branca (par)', 3, 'Lâmpadas', 1, 'EMPRESA', 11.94, 7.50, 0.00),
  (108, 60, 7, 'LP-003', 'Lâmpada LED H7 6000K', 3, 'Lâmpadas', 4, 'EMPRESA', 41.14, 28.00, 0.00),
  (109, 61, 5, 'LP-001', 'Lâmpada H4 Super Branca 55W', 3, 'Lâmpadas', 1, 'EMPRESA', 15.54, 9.00, 0.00),
  (110, 61, 15, 'AC-003', 'Relé Auxiliar 12V 40A', 4, 'Acessórios', 1, 'EMPRESA', 13.42, 8.20, 0.00),
  (111, 62, 2, 'SQ-002', 'Soquete Lâmpada H4', 2, 'Soquetes', 1, 'EMPRESA', 11.14, 7.00, 0.00),
  (112, 63, 9, 'CH-001', 'Chicote Elétrico Farol H4', 1, 'Chicotes', 1, 'EMPRESA', 23.54, 14.00, 0.00),
  (113, 63, 13, 'AC-001', 'Fusível Lâmina Kit 10un', 4, 'Acessórios', 6, 'EMPRESA', 7.46, 3.80, 0.00);

-- SEQUENCIA_VENDA (último número usado; a próxima venda finalizada recebe 64)
INSERT INTO sequencia_venda (id, ultimo_numero) VALUES (1, 63)
  ON DUPLICATE KEY UPDATE ultimo_numero = GREATEST(ultimo_numero, 63);

-- MOVIMENTACAO_ESTOQUE (entradas e saídas com o estoque antes e depois)
INSERT INTO movimentacao_estoque (id, tipo, quantidade, quantidade_antes, quantidade_depois, justificativa, nome_produto, categoria_nome, data_hora, fk_produto, fk_usuario) VALUES
  (1, 'ENTRADA', 50, 10, 60, NULL, 'Soquete Pingo T10 Universal', 'Soquetes', '2026-08-21 09:00:00', 3, 1),
  (2, 'ENTRADA', 30, 20, 50, NULL, 'Soquete Lâmpada H7', 'Soquetes', '2026-08-25 10:30:00', 1, 2),
  (3, 'ENTRADA', 40, 5, 45, NULL, 'Fusível Lâmina Kit 10un', 'Acessórios', '2026-09-01 08:45:00', 13, 1),
  (4, 'SAIDA', 2, 7, 5, 'Peça com defeito de fábrica', 'Lâmpada LED H7 6000K', 'Lâmpadas', '2026-09-05 11:20:00', 7, 2),
  (5, 'ENTRADA', 20, 4, 24, NULL, 'Buzina Caracol 12V', 'Buzinas', '2026-09-10 09:15:00', 17, 3),
  (6, 'SAIDA', 1, 13, 12, 'Avaria no armazenamento', 'Lâmpada Farol Xenon D2S', 'Lâmpadas', '2026-09-14 16:00:00', 8, 1),
  (7, 'ENTRADA', 25, 11, 36, NULL, 'Chicote Elétrico Farol H4', 'Chicotes', '2026-09-20 10:00:00', 9, 2),
  (8, 'SAIDA', 3, 5, 2, 'Perda por umidade', 'Terminal Olhal Kit 50un', 'Acessórios', '2026-09-28 13:40:00', 16, 3),
  (9, 'ENTRADA', 15, 3, 18, NULL, 'Lâmpada Pingo LED T10 Branca (par)', 'Lâmpadas', '2026-10-02 09:30:00', 6, 1),
  (10, 'SAIDA', 1, 4, 3, 'Uso interno na oficina', 'Chicote Buzina Universal', 'Chicotes', '2026-10-08 15:10:00', 11, 2),
  (11, 'ENTRADA', 30, 4, 34, NULL, 'Lâmpada H4 Super Branca 55W', 'Lâmpadas', '2026-10-12 08:50:00', 5, 1),
  (12, 'SAIDA', 2, 3, 1, 'Peça com defeito de fábrica', 'Buzina Ar Pneumática', 'Buzinas', '2026-10-18 14:25:00', 20, 3),
  (13, 'ENTRADA', 10, 1, 11, NULL, 'Buzina Eletrônica Dupla', 'Buzinas', '2026-10-22 10:05:00', 18, 2);
