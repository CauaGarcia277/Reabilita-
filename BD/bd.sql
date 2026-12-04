CREATE DATABASE Reabelita;
USE Reabelita;
Drop database Reabelita;
CREATE TABLE Usuario(
    idUsuario INT AUTO_INCREMENT PRIMARY KEY,
    userLogin VARCHAR(80) NOT NULL,
    senha VARCHAR(20) NOT NULL
);
 
CREATE TABLE Paciente(
    idPaciente INT AUTO_INCREMENT PRIMARY KEY,
    idUsuario INT NOT NULL,
    nome VARCHAR(100) NOT NULL,
    CPF CHAR(11) NOT NULL UNIQUE,
    data_nascimento DATE NOT NULL,
    contato CHAR(11) NOT NULL,
    cep CHAR(8) NOT NULL,               
 
    CONSTRAINT fk_Paciente_Usuario FOREIGN KEY (idUsuario) REFERENCES Usuario(idUsuario) ON DELETE CASCADE     
);
 
CREATE TABLE Ficha(
    idFicha INT AUTO_INCREMENT PRIMARY KEY,
    idPaciente INT NOT NULL,
    intolerancia VARCHAR(100),
    metodo_tratamento VARCHAR(100),
    queixa_principal VARCHAR(100),
    plano_terapeutico VARCHAR(100),
 
    CONSTRAINT fk_ficha_paciente FOREIGN KEY (idPaciente) REFERENCES Paciente(idPaciente) 
);
 
CREATE TABLE Exame_complementar(
    idExame INT AUTO_INCREMENT PRIMARY KEY,
    idFicha INT NOT NULL,
    exame VARCHAR(100) NOT NULL,
 
    CONSTRAINT fk_exame_ficha FOREIGN KEY (idFicha) REFERENCES Ficha(idFicha) ON DELETE CASCADE         
);
 
CREATE TABLE CID(
    idCid INT AUTO_INCREMENT PRIMARY KEY,
    CID VARCHAR(4) UNIQUE
);
 
CREATE TABLE Ficha_CID(
    idFicha INT NOT NULL,
    idCID INT NOT NULL,
 
    CONSTRAINT pk_FichaCID PRIMARY KEY (idFicha, idCID),
    CONSTRAINT fk_FichaCID_ficha FOREIGN KEY (idFicha) REFERENCES Ficha(idFicha) ON DELETE CASCADE,       
    CONSTRAINT fk_FichaCID_CID FOREIGN KEY (idCID) REFERENCES CID(idCid)
);
 
CREATE TABLE Sessao(
    idSessao INT AUTO_INCREMENT PRIMARY KEY,
    idPaciente INT NOT NULL,
    numero_sessao INT NOT NULL,
    data_sessao DATE NULL,                                  
    status VARCHAR(12) NOT NULL DEFAULT 'AGENDADA',         
    observacao VARCHAR(100),
    progresso VARCHAR(50),                                  
    tratamento_adicional VARCHAR(100),
    resposta_pos_atendimento VARCHAR(100),
    planejamento_prox_sessao VARCHAR(100),
    lucro DECIMAL(6,2) NOT NULL,
 
    CONSTRAINT fk_sessao_paciente FOREIGN KEY (idPaciente) REFERENCES Paciente(idPaciente) ON DELETE CASCADE   
);