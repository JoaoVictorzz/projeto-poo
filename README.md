# Space Survivor

Space Survivor é um jogo de sobrevivência espacial desenvolvido em Java, no qual o jogador controla uma nave, 
enfrenta diferentes tipos de inimigos, desvia de obstáculos e coleta power-ups.
O jogo possui duas fases, com dificuldade progressiva, e termina com a vitória do jogador ou com o fim de jogo.


## Capturas de tela

![Menu inicial](capturas-de-tela/menu.png)
![Jogo em andamento](capturas-de-tela/jogo.png)
![Tela de pausa](capturas-de-tela/pausa.png)
![Fim de jogo](capturas-de-tela/fim.png)

## Integrantes

- João Vinícius
- Cauã Barbosa
- Nicolas Klivert

## Funcionalidades

- Menu inicial com opções de jogar, visualizar controles e sair.
- Duas fases com cenários e dificuldades diferentes.
- Transição entre as fases conforme a pontuação alcançada.
- Tela de pausa, tela de conclusão da primeira fase, tela de fim de jogo e tela de vitória.
- Movimentação da nave em quatro direções.
- Direcionamento da nave utilizando o mouse.
- Sistema de disparos e detecção de colisões.
- Cinco tipos de inimigos: comum, veloz, kamikaze, tanque e oscilante.
- Power-ups de vida, velocidade e escudo.
- Obstáculos espaciais: asteroides e lixo espacial.
- Sistema de dificuldade progressiva, com aumento da frequência de surgimento dos inimigos.
- Efeitos visuais com partículas e mensagens de feedback ao coletar power-ups.
- Sistema de pontuação e vidas.
- Ranking das 5 melhores pontuações salvo em arquivo, mantido entre execuções.

## Controles

| Ação | Comando |
|---|---|
| Movimentar para cima | W |
| Movimentar para baixo | S |
| Movimentar para a esquerda | A |
| Movimentar para a direita | D |
| Direcionar a nave | Movimento do mouse |
| Disparar | Clique esquerdo do mouse |
| Pausar | Botão PAUSAR na interface |

## Como configurar e executar

### Requisitos

- Java Development Kit (JDK) 21 ou superior.
- IntelliJ IDEA (apenas para executar pelo código-fonte).

### Configuração do projeto

1. Clone ou baixe o repositório.
2. Abra o projeto no IntelliJ IDEA.
3. Configure o JDK 21 ou superior nas configurações do projeto.
4. Certifique-se de que a pasta "src" esteja configurada como Sources Root.
5. Configure a pasta "recursos" como Resources Root, para que as imagens utilizadas pelo jogo sejam carregadas corretamente.

### Execução

1. Localize o arquivo "Main.java", na pasta "src".
2. Abra a classe no IntelliJ IDEA.
3. Execute o método "main()" utilizando a opção Run.

### Execução pelo JAR

O repositório inclui o arquivo executável `projeto-poo.jar`, com as dependências e as imagens incluídas. É necessário ter o Java 21 ou superior instalado.

1. Mantenha a pasta `dados/` na mesma pasta do arquivo `.jar` (já é assim na raiz do repositório).
2. Abra o terminal nessa pasta.
3. Execute:

   java -jar projeto-poo.jar

Importante: execute o comando a partir da pasta que contém `dados/`, caso contrário o ranking não será encontrado.

## Estrutura do sistema

O projeto está organizado em pacotes, separando as responsabilidades de inicialização, entidades, mecânicas, cenários e interfaces gráficas.

```
.
├── src/
│   ├── Main.java
│   ├── base/
│   │   ├── Janela.java
│   │   └── Jogo.java
│   ├── cenario/
│   │   └── Cenario.java
│   ├── jogo/
│   │   ├── SpaceSurvivor.java
│   │   ├── entidades/
│   │   │   ├── MensagemPowerUp.java
│   │   │   ├── Nave.java
│   │   │   ├── ObjetoJogo.java
│   │   │   ├── Particula.java
│   │   │   ├── Projetil.java
│   │   │   ├── inimigos/
│   │   │   │   ├── Inimigo.java
│   │   │   │   ├── InimigoComum.java
│   │   │   │   ├── InimigoKamikaze.java
│   │   │   │   ├── InimigoOscilante.java
│   │   │   │   ├── InimigoTanque.java
│   │   │   │   └── InimigoVeloz.java
│   │   │   ├── obstaculos/
│   │   │   │   ├── Obstaculo.java
│   │   │   │   ├── Asteroide.java
│   │   │   │   └── LixoEspacial.java
│   │   │   └── powerups/
│   │   │       ├── PowerUp.java
│   │   │       ├── PowerUpEscudo.java
│   │   │       ├── PowerUpVelocidade.java
│   │   │       └── PowerUpVida.java
│   │   ├── mecanicas/
│   │   │   ├── Botao.java
│   │   │   ├── Controles.java
│   │   │   ├── Dificuldade.java
│   │   │   ├── EstadosDoJogo.java
│   │   │   ├── FabricaInimigos.java
│   │   │   ├── FabricaObstaculo.java
│   │   │   ├── GeradorParticulas.java
│   │   │   ├── GerenciadorColisoes.java
│   │   │   └── GerenciadorPowerUps.java
│   │   │   ├── GerenciadorFase.java
│   │   │   ├── GerenciadorSpawn.java
│   │   │   └── GerenciadorTiros.java
│   │   ├── persistencia/
│   │   │   └── GerenciadorRanking.java
│   │   └── util/
│   │       └── CarregadorImagem.java
│   └── telas/
│       ├── Hud.java
│       ├── TelaInicial.java
│       ├── TelaPausa.java
│       ├── TelaFimDeJogo.java
│       ├── TelaFase1Concluida.java
│       ├── TelaVitoria.java
│       └── UtilidadesTelas.java
├── recursos/
│   └── (imagens do jogo)
├── dados/
│   └── ranking.txt
├── capturas-de-tela/
│   ├── menu.png
│   ├── jogo.png
│   ├── pausa.png
│   └── fim.png
├── projeto-poo.jar
└── README.md
```

## Descrição dos pacotes

- base: contém as classes responsáveis pela estrutura básica, inicialização e gerenciamento da janela do jogo.
- cenario: controla a renderização dos cenários e elementos visuais de fundo.
- jogo: contém a classe principal (`SpaceSurvivor`), que controla os estados do jogo, as fases e a pontuação, e coordena os gerenciadores.
- jogo.entidades: reúne as entidades presentes na aplicação, como nave, projéteis e partículas.
- jogo.entidades.inimigos: contém a hierarquia de inimigos e seus diferentes comportamentos.
- jogo.entidades.obstaculos: implementa os obstáculos presentes nas fases.
- jogo.entidades.powerups: implementa os itens coletáveis e seus efeitos.
- jogo.mecanicas: reúne os controles, gerenciamento de dificuldade, estados do jogo, fábricas de objetos e os gerenciadores da partida:
  - `GerenciadorColisoes`: verifica as colisões (tiro × inimigo, tiro × obstáculo, nave × inimigo, nave × obstáculo) e controla o intervalo de 1 segundo entre um dano e outro.
  - `GerenciadorPowerUps`: sorteia, move e coleta os power-ups e mostra as mensagens de coleta.
  - `GeradorParticulas`: cria, atualiza e desenha as partículas de dano e de explosão.
  - `GerenciadorFase`: controla a progressão das fases e verifica as condições de conclusão e vitória.
  - `GerenciadorSpawn`: controla o surgimento de inimigos e obstáculos durante a partida, utilizando as fábricas e a dificuldade atual.
  - `GerenciadorTiros`: gerencia os projéteis do jogador, incluindo os disparos e sua movimentação.
- telas: contém as classes responsáveis pelas interfaces e telas apresentadas durante a execução, incluindo o `Hud` (pontuação, vidas e botão de pausa).
- jogo.persistencia: leitura e gravação do ranking em arquivo de texto.
- dados: pasta com o arquivo `ranking.txt`, usado pela persistência.
- recursos: imagens utilizadas pelo jogo.
- capturas-de-tela: imagens da interface do jogo, usadas neste README.
- jogo.util: classes utilitárias de apoio.

## Decisões de orientação a objetos

O desenvolvimento utiliza conceitos fundamentais de Programação Orientada a Objetos:

- Abstração: utilização de classes abstratas, como "Inimigo", "PowerUp" e "Obstaculo", para definir características e comportamentos comuns.
- Herança: especialização das classes abstratas por meio de subclasses que implementam comportamentos específicos.
- Polimorfismo: utilização de referências às classes-base para trabalhar com diferentes tipos de inimigos, obstáculos e power-ups.
- Encapsulamento: proteção dos atributos das classes e controle de acesso por meio de métodos.
- Interfaces: utilização de "ObjetoJogo" para estabelecer comportamentos comuns entre diferentes entidades.
- Padrão Factory: utilização de "FabricaInimigos" e "FabricaObstaculo" para centralizar a criação de objetos.
- Composição: a classe principal "SpaceSurvivor" delega partes da partida a objetos especializados, como "GerenciadorColisoes", "GerenciadorPowerUps", "GeradorParticulas", "GerenciadorSpawn", "GerenciadorTiros", "GerenciadorFase" e "Hud", em vez de concentrar toda a lógica em uma única classe.
- Reutilização e responsabilidade única: a classe "CarregadorImagem", do pacote "jogo.util", centraliza o carregamento das imagens, evitando código repetido nas entidades, telas e no cenário.
## Persistência de dados

O ranking das 5 melhores pontuações é salvo em `dados/ranking.txt`, com uma pontuação por linha.

- A pontuação é gravada ao fim de cada partida, em caso de derrota ou de vitória.
- Logo depois de gravar, o arquivo é lido de novo e as 5 melhores pontuações aparecem na tela de fim de jogo e na tela de vitória, com a pontuação da partida destacada em amarelo.
- Se o arquivo ou a pasta não existirem, são criados automaticamente.
- Linhas inválidas no arquivo são ignoradas.

A lógica fica na classe `GerenciadorRanking`, isolada do restante do jogo.

