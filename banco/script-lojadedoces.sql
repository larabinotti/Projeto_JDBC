DROP DATABASE IF EXISTS loja_doces;
CREATE DATABASE loja_doces;
USE loja_doces;

-- Loja: dona dos doces
CREATE TABLE loja (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    nome     VARCHAR(100) NOT NULL,
    endereco VARCHAR(150),
    telefone VARCHAR(20)
);

-- Doce: superclasse (atributos comuns a todos os doces)
CREATE TABLE doce (
    id_doce            INT AUTO_INCREMENT PRIMARY KEY,
    nome               VARCHAR(100)  NOT NULL,
    preco              DECIMAL(10,2) NOT NULL,
    peso_gramas        DECIMAL(10,2),
    calorias           INT,
    quantidade_estoque INT DEFAULT 0,
    tipo               VARCHAR(20)   NOT NULL,
    id_loja            INT NOT NULL,
    FOREIGN KEY (id_loja) REFERENCES loja(id)
);

-- Subclasses: cada tabela guarda só os atributos próprios
-- e usa o mesmo id da tabela doce (herança tabela-por-subclasse)
CREATE TABLE brigadeiro (
    id_doce        INT PRIMARY KEY,
    granulado      BOOLEAN,
    tipo_chocolate VARCHAR(50),
    gourmet        BOOLEAN,
    FOREIGN KEY (id_doce) REFERENCES doce(id_doce) ON DELETE CASCADE
);

CREATE TABLE bolo (
    id_doce       INT PRIMARY KEY,
    sabor_massa   VARCHAR(50),
    recheio       VARCHAR(50),
    numero_fatias INT,
    FOREIGN KEY (id_doce) REFERENCES doce(id_doce) ON DELETE CASCADE
);

CREATE TABLE pudim (
    id_doce           INT PRIMARY KEY,
    sabor             VARCHAR(50),
    tipo_calda        VARCHAR(50),
    percentual_acucar DECIMAL(5,2),
    FOREIGN KEY (id_doce) REFERENCES doce(id_doce) ON DELETE CASCADE
);

CREATE TABLE trufa (
    id_doce   INT PRIMARY KEY,
    recheio   VARCHAR(50),
    cobertura VARCHAR(50),
    alcoolica BOOLEAN,
    FOREIGN KEY (id_doce) REFERENCES doce(id_doce) ON DELETE CASCADE
);

-- Dados de exemplo
INSERT INTO loja (nome, endereco, telefone) VALUES
    ('Doce Sabor', 'Rua das Flores, 123', '(11) 99999-0000'),
    ('Casa do Pudim', 'Av. Paulista, 1000', '(11) 98888-1111');

INSERT INTO doce (nome, preco, peso_gramas, calorias, quantidade_estoque, tipo, id_loja) VALUES
    ('Brigadeiro tradicional', 2.50, 20, 90, 100, 'BRIGADEIRO', 1),
    ('Bolo de cenoura', 45.00, 1200, 3600, 5, 'BOLO', 1),
    ('Pudim de leite', 38.00, 800, 2400, 3, 'PUDIM', 2),
    ('Trufa de maracujá', 4.00, 30, 140, 40, 'TRUFA', 1);

INSERT INTO brigadeiro (id_doce, granulado, tipo_chocolate, gourmet) VALUES (1, TRUE, 'Ao leite', FALSE);
INSERT INTO bolo (id_doce, sabor_massa, recheio, numero_fatias) VALUES (2, 'Cenoura', 'Sem recheio', 12);
INSERT INTO pudim (id_doce, sabor, tipo_calda, percentual_acucar) VALUES (3, 'Leite condensado', 'Caramelo', 25.00);
INSERT INTO trufa (id_doce, recheio, cobertura, alcoolica) VALUES (4, 'Maracujá', 'Chocolate branco', FALSE);
