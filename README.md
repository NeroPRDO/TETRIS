# Tetris Game Java Swing

> Jogo Tetris completo em Java Swing, com peças clássicas, rotação, pontuação, níveis, próxima peça, ghost piece e compatibilidade com NetBeans + Maven.

---

![Demonstração do Tetris](./assets/tetris-demo.gif)

---

## Descrição do Projeto

Este projeto é uma implementação do clássico **Tetris**, desenvolvida em **Java Swing**, com renderização customizada e estrutura preparada para abrir diretamente no **NetBeans**.

A proposta desta versão é entregar uma base sólida e organizada para evoluções futuras, com foco em jogabilidade, portabilidade e clareza de código.

O jogo já inclui:

- as 7 peças clássicas do Tetris;
- movimentação lateral;
- rotação para os dois lados;
- queda automática;
- **soft drop** e **hard drop**;
- **ghost piece**;
- prévia da próxima peça;
- sistema de pontuação;
- nível e contagem de linhas;
- pausa e reinício;
- tela de **Game Over**.

---

## Pré-requisitos

Para executar este projeto, é recomendado ter:

- **Java JDK 21** ou superior;
- **Apache Maven 3.6+**;
- **NetBeans IDE** com suporte a projetos Maven.

---

## Estrutura do Projeto

```text
tetris-game-netbeans/
├── assets/
│   └── tetris-demo.gif              # GIF da demonstração
├── nbactions.xml                    # Ações de execução para o NetBeans
├── pom.xml                          # Configuração Maven
├── README.md                        # Documentação principal do projeto
└── src/
   └── main/
      └── java/
         └── io/
            └── github/
               └── neroprdo/
                  └── tetrisgame/
                     ├── Piece.java
                     ├── TetrisApplication.java
                     ├── TetrisFrame.java
                     ├── TetrisPanel.java
                     └── TetrominoType.java
```

---

## Como Executar no NetBeans

1. Abra o **NetBeans**.
2. Vá em **File > Open Project**.
3. Selecione a pasta `tetris-game-netbeans`.
4. Aguarde o projeto Maven carregar.
5. Clique em **Run Project**.

---

## Como Executar pelo Terminal

Na pasta raiz do projeto, use:

```bash
mvn clean compile
mvn exec:java
```

---

## Controles do Jogo

- **← / →**: mover para a esquerda ou direita
- **↓**: soft drop
- **↑** ou **X**: girar no sentido horário
- **Z**: girar no sentido anti-horário
- **Espaço**: hard drop
- **P**: pausar
- **R**: reiniciar

---

## Mecânicas Implementadas

### 1. Peças clássicas
O jogo possui as 7 peças tradicionais do Tetris:

- I
- O
- T
- S
- Z
- J
- L

### 2. Sistema de rotação
As peças podem girar para os dois lados, com uma lógica simples de ajuste lateral para melhorar a jogabilidade.

### 3. Limpeza de linhas
Quando uma linha é preenchida completamente, ela é removida e o tabuleiro é reorganizado automaticamente.

### 4. Progressão de dificuldade
O jogo aumenta o nível conforme mais linhas são limpas, e a velocidade de queda acelera gradualmente.

### 5. Ghost piece
Uma projeção da peça atual mostra onde ela irá pousar, facilitando o posicionamento.

### 6. Próxima peça
Há uma caixa lateral que exibe a próxima peça a ser jogada.

---

## Arquitetura do Código

### `TetrisApplication.java`
Ponto de entrada da aplicação. Inicializa a interface com `SwingUtilities.invokeLater(...)`.

### `TetrisFrame.java`
Configura a janela principal do jogo.

### `TetrisPanel.java`
É a classe central do projeto. Controla:

- renderização;
- tabuleiro;
- queda das peças;
- entrada do teclado;
- colisão;
- limpeza de linhas;
- score;
- nível;
- estado de pausa e Game Over.

### `TetrominoType.java`
Define as peças e seus formatos de rotação.

### `Piece.java`
Representa a peça atual, com posição, rotação e movimentação.


---

## Possíveis Melhorias Futuras

- hold piece;
- recorde salvo localmente;
- menu inicial;
- efeitos sonoros;
- animação ao limpar linhas;
- temas visuais;
- partículas;
- wall kick mais avançado;

---

## Objetivo do Projeto

Este projeto foi desenvolvido como estudo prático de:

- lógica de jogos 2D;
- orientação a objetos em Java;
- renderização com Swing;
- manipulação de teclado;
- controle de estados de jogo;
- organização de projeto Maven para NetBeans.
