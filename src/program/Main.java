package program;

import java.util.Random;
import java.util.Scanner;

public class Main {
    // =========================================================
    // VARIÁVEIS GLOBAIS (estado do jogo)
    // =========================================================
    static Scanner sc = new Scanner(System.in);
    static Random rd = new Random();

    static char[][] tabuleiro;
    static int tamanho;

    static String jogador1, jogador2;
    static char simbolo1, simbolo2;
    static int opcao; // 1 = 2 jogadores, 2 = contra máquina

    static int vitoria1 = 0, vitoria2 = 0, empate = 0;

    // =========================================================
    // MAIN
    // =========================================================
    public static void main(String[] args) {
        exibirBanner();
        configurarJogo();

        int escolha;
        do {
            tabuleiro = criarTabuleiro(tamanho);
            int resultado = jogar();
            contabilizarResultado(resultado);
            mostrarPlacar();

            System.out.println("==============================");
            System.out.println("=      1-Jogar novamente     =");
            System.out.println("=       2-Encerrar jogo      =");
            System.out.println("==============================");
            escolha = lerInteiroValido(1, 2);
        } while (escolha == 1);

        System.out.println("\n==============================");
        System.out.println("=       Jogo encerrado       =");
        System.out.println("==============================");
        sc.close();
    }

    // =========================================================
    // CONFIGURAÇÃO INICIAL
    // =========================================================
    static void exibirBanner() {
        System.out.println("==============================");
        System.out.println("=        JOGO DA VELHA       =");
        System.out.println("==============================\n");
    }

    static void configurarJogo() {
        // Modo de jogo
        System.out.println("==============================");
        System.out.println("=    1 - Jogar 2 players     =");
        System.out.println("=    2 - Jogar vs máquina    =");
        System.out.println("==============================");
        opcao = lerInteiroValido(1, 2);

        // Nomes
        System.out.print("\nDigite o nome do jogador 1: ");
        jogador1 = sc.next();

        if (opcao == 1) {
            System.out.print("Digite o nome do jogador 2: ");
            jogador2 = sc.next();
        } else {
            jogador2 = "Maquina";
        }

        // Símbolos
        simbolo1 = lerSimboloValido("\nEscolha o símbolo do jogador 1: ", ' ');
        if (opcao == 2) {
            simbolo2 = lerSimboloValido("Escolha o símbolo da máquina: ", simbolo1);
        } else {
            simbolo2 = lerSimboloValido("Escolha o símbolo do jogador 2: ", simbolo1);
        }

        // Tamanho do tabuleiro
        System.out.println("\n==============================");
        System.out.println("=     Tipos de tabuleiro     =");
        System.out.println("=         1 - 3x3            =");
        System.out.println("=         2 - 5x5            =");
        System.out.println("=         3 - 7x7            =");
        System.out.println("==============================");
        int tipo = lerInteiroValido(1, 3);

        switch (tipo) {
            case 1: tamanho = 3; break;
            case 2: tamanho = 5; break;
            case 3: tamanho = 7; break;
        }
    }

    // =========================================================
    // LOOP PRINCIPAL DE UMA PARTIDA
    // =========================================================
    static int jogar() {
        // Sorteia quem começa
        char jogadorAtual = sortearInicio();
        String nomeAtual = (jogadorAtual == simbolo1) ? jogador1 : jogador2;
        System.out.println("\n>> " + nomeAtual + " começa a partida!\n");

        mostrarTabuleiro();

        while (true) {
            // Exibe de quem é a vez
            nomeAtual = (jogadorAtual == simbolo1) ? jogador1 : jogador2;
            System.out.println("Vez de: " + nomeAtual + " [" + jogadorAtual + "]");

            // Realiza a jogada
            realizarJogada(jogadorAtual);
            mostrarTabuleiro();

            // Verifica vitória
            if (verificarVitoria(jogadorAtual)) {
                System.out.println("==============================");
                System.out.printf("=      %-20s  =\n", nomeAtual + " venceu!");
                System.out.println("==============================");
                return (jogadorAtual == simbolo1) ? 1 : 2;
            }

            // Verifica empate
            if (tabuleiroCheio()) {
                System.out.println("==============================");
                System.out.println("=           Empate!          =");
                System.out.println("==============================");
                return 0;
            }

            // Troca o jogador
            jogadorAtual = (jogadorAtual == simbolo1) ? simbolo2 : simbolo1;
        }
    }

    // =========================================================
    // JOGADA (humano ou máquina)
    // =========================================================
    static void realizarJogada(char jogadorAtual) {
        boolean jogadaValida = false;

        while (!jogadaValida) {
            int ln, cl;

            if (opcao == 2 && jogadorAtual == simbolo2) {
                // Máquina escolhe entre as posições livres
                int[] pos = escolherPosicaoMaquina();
                ln = pos[0];
                cl = pos[1];
                System.out.println("Máquina jogou em: linha " + ln + ", coluna " + cl);
            } else {
                System.out.println("Digite a linha e a coluna (0 até " + (tamanho - 1) + "):");
                ln = lerInteiroValido(0, tamanho - 1);
                cl = lerInteiroValido(0, tamanho - 1);
            }

            if (tabuleiro[ln][cl] != ' ') {
                System.out.println("Posição ocupada! Tente novamente.\n");
            } else {
                tabuleiro[ln][cl] = jogadorAtual;
                jogadaValida = true;
            }
        }
    }

    // =========================================================
    // IA DA MÁQUINA
    // =========================================================
    static int[] escolherPosicaoMaquina() {
        // 1. Tenta vencer
        int[] ataque = encontrarJogadaVencedora(simbolo2);
        if (ataque != null) return ataque;

        // 2. Tenta bloquear o jogador 1
        int[] defesa = encontrarJogadaVencedora(simbolo1);
        if (defesa != null) return defesa;

        // 3. Tenta ocupar o centro
        int centro = tamanho / 2;
        if (tabuleiro[centro][centro] == ' ') return new int[]{centro, centro};

        // 4. Tenta ocupar um canto livre
        int[][] cantos = {{0, 0}, {0, tamanho-1}, {tamanho-1, 0}, {tamanho-1, tamanho-1}};
        for (int[] canto : cantos) {
            if (tabuleiro[canto[0]][canto[1]] == ' ') return canto;
        }

        // 5. Qualquer posição livre
        return escolherPosicaoAleatoria();
    }

    // Verifica se existe uma jogada que faz 'simbolo' vencer (linha/coluna/diagonal quase cheia)
    static int[] encontrarJogadaVencedora(char simbolo) {
        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {
                if (tabuleiro[i][j] == ' ') {
                    tabuleiro[i][j] = simbolo;
                    if (verificarVitoria(simbolo)) {
                        tabuleiro[i][j] = ' '; // desfaz
                        return new int[]{i, j};
                    }
                    tabuleiro[i][j] = ' '; // desfaz
                }
            }
        }
        return null;
    }

    static int[] escolherPosicaoAleatoria() {
        // Coleta posições livres e sorteia uma
        int livres = 0;
        for (int i = 0; i < tamanho; i++)
            for (int j = 0; j < tamanho; j++)
                if (tabuleiro[i][j] == ' ') livres++;

        int[][] posLivres = new int[livres][2];
        int idx = 0;
        for (int i = 0; i < tamanho; i++)
            for (int j = 0; j < tamanho; j++)
                if (tabuleiro[i][j] == ' ') posLivres[idx++] = new int[]{i, j};

        return posLivres[rd.nextInt(livres)];
    }

    // =========================================================
    // VERIFICAÇÕES
    // =========================================================
    static boolean verificarVitoria(char jog) {
        // Linhas
        for (int i = 0; i < tamanho; i++) {
            boolean ganhou = true;
            for (int j = 0; j < tamanho; j++) {
                if (tabuleiro[i][j] != jog) { ganhou = false; break; }
            }
            if (ganhou) return true;
        }

        // Colunas
        for (int j = 0; j < tamanho; j++) {
            boolean ganhou = true;
            for (int i = 0; i < tamanho; i++) {
                if (tabuleiro[i][j] != jog) { ganhou = false; break; }
            }
            if (ganhou) return true;
        }

        // Diagonal principal
        boolean ganhou = true;
        for (int i = 0; i < tamanho; i++) {
            if (tabuleiro[i][i] != jog) { ganhou = false; break; }
        }
        if (ganhou) return true;

        // Diagonal secundária
        ganhou = true;
        for (int i = 0; i < tamanho; i++) {
            if (tabuleiro[i][tamanho - 1 - i] != jog) { ganhou = false; break; }
        }
        return ganhou;
    }

    static boolean tabuleiroCheio() {
        for (int i = 0; i < tamanho; i++)
            for (int j = 0; j < tamanho; j++)
                if (tabuleiro[i][j] == ' ') return false;
        return true;
    }

    // =========================================================
    // PLACAR E RESULTADO
    // =========================================================
    static void contabilizarResultado(int resultado) {
        if (resultado == 1)      vitoria1++;
        else if (resultado == 2) vitoria2++;
        else                     empate++;
    }

    static void mostrarPlacar() {
        System.out.println("\n==============================");
        System.out.println("=           Placar           =");
        System.out.println("==============================");
        System.out.printf("  %-12s: %d vitória(s)\n", jogador1, vitoria1);
        System.out.printf("  %-12s: %d vitória(s)\n", jogador2, vitoria2);
        System.out.println("  Empates    : " + empate);
        System.out.println("==============================\n");
    }

    // =========================================================
    // TABULEIRO
    // =========================================================
    static char[][] criarTabuleiro(int tam) {
        char[][] tab = new char[tam][tam];
        for (int i = 0; i < tam; i++)
            for (int j = 0; j < tam; j++)
                tab[i][j] = ' ';
        return tab;
    }

    static void mostrarTabuleiro() {
        System.out.print("\n   ");
        for (int j = 0; j < tamanho; j++) {
            System.out.print(" " + j + " ");
            if (j < tamanho - 1) System.out.print(" ");
        }
        System.out.println();

        for (int i = 0; i < tamanho; i++) {
            System.out.print(" " + i + " ");
            for (int j = 0; j < tamanho; j++) {
                System.out.print(" " + tabuleiro[i][j] + " ");
                if (j < tamanho - 1) System.out.print("|");
            }
            System.out.println();
            if (i < tamanho - 1) {
                System.out.print("   ");
                for (int j = 0; j < tamanho; j++) {
                    System.out.print("---");
                    if (j < tamanho - 1) System.out.print("+");
                }
                System.out.println();
            }
        }
        System.out.println();
    }

    // =========================================================
    // UTILITÁRIOS DE ENTRADA
    // =========================================================

    // Lê um inteiro garantindo que esteja entre min e max
    static int lerInteiroValido(int min, int max) {
        int valor;
        while (true) {
            if (sc.hasNextInt()) {
                valor = sc.nextInt();
                if (valor >= min && valor <= max) return valor;
            } else {
                sc.next(); // descarta token inválido
            }
            System.out.println("Entrada inválida. Digite um número entre " + min + " e " + max + ":");
        }
    }

    // Lê um char garantindo que não seja igual ao símbolo já escolhido
    static char lerSimboloValido(String mensagem, char proibido) {
        char simbolo;
        while (true) {
            System.out.print(mensagem);
            String entrada = sc.next();
            if (entrada.length() == 0) {
                System.out.println("Digite pelo menos um caractere.");
                continue;
            }
            simbolo = entrada.charAt(0);
            if (simbolo == proibido) {
                System.out.println("Símbolo igual ao do outro jogador! Escolha outro.");
            } else {
                return simbolo;
            }
        }
    }

    // Sorteia quem começa e retorna o símbolo do jogador sorteado
    static char sortearInicio() {
        int sorteio = rd.nextInt(2); // 0 ou 1
        return (sorteio == 0) ? simbolo1 : simbolo2;
    }
}
