import java.io.*;
import java.net.*;
import java.util.*;

/**
 * Servidor de Mensagens baseado em Sockets e Multithreading.
 * <p>
 * Esta classe é responsável por:
 * 1. Carregar as mensagens do arquivo de texto.
 * 2. Aceitar conexões de múltiplos clientes na porta definida.
 * 3. Delegar o atendimento de cada cliente para uma thread separada.
 * </p>
 * * @author David Rodrigues Sousa
 * * @author Matheus Rafael Almeida de Andrade
 */
public class Servidor {

    /** Porta onde o servidor aguardará conexões. */
    private static final int PORTA = 12345;

    /** Lista em memória contendo todas as mensagens carregadas do arquivo. */
    private static List<String> mensagens = new ArrayList<>();

    /**
     * Método principal que inicializa o servidor.
     * * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        carregarMensagens();

        try (ServerSocket serverSocket = new ServerSocket(PORTA)) {
            System.out.println("Servidor rodando na porta " + PORTA);
            System.out.println("Aguardando conexões...");

            // Loop infinito para aceitar conexões continuamente
            while (true) {
                // Bloqueia a execução até que um cliente se conecte
                Socket socket = serverSocket.accept();
                System.out.println("Cliente conectado: " + socket.getInetAddress());

                // Cria uma nova Thread para atender o cliente em paralelo
                // Isso satisfaz o requisito de arquitetura paralela [cite: 34, 35]
                new Thread(new TratarCliente(socket)).start();
            }
        } catch (IOException e) {
            System.err.println("Erro fatal no servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Lê o arquivo 'mensagens.txt' e carrega as frases para a memória.
     * O formato esperado é:
     * Linha 1: Quantidade total de mensagens (M)
     * Linhas seguintes: As mensagens propriamente ditas.
     */
    private static void carregarMensagens() {
        try (BufferedReader reader = new BufferedReader(new FileReader("mensagens.txt"))) {
            String linhaQtd = reader.readLine();
            if (linhaQtd != null) {
                int qtd = Integer.parseInt(linhaQtd); // Lê o total M [cite: 40]
                for (int i = 0; i < qtd; i++) {
                    String msg = reader.readLine();
                    if (msg != null) mensagens.add(msg);
                }
                System.out.println(qtd + " mensagens carregadas com sucesso.");
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler mensagens.txt: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Erro no formato do arquivo de mensagens.");
        }
    }

    /**
     * Classe interna (Runnable) responsável por tratar a comunicação com um único cliente.
     * Implementa a lógica do protocolo e a persistência da conexão.
     */
    private static class TratarCliente implements Runnable {
        private Socket socket;

        /**
         * Construtor do tratador de cliente.
         * @param socket O socket da conexão estabelecida.
         */
        public TratarCliente(Socket socket) {
            this.socket = socket;
        }

        /**
         * Executa a lógica de atendimento ao cliente.
         * Lê a requisição, processa a mensagem e envia a resposta.
         */
        @Override
        public void run() {
            try (
                    // Streams para troca de dados primitivos e Strings
                    DataInputStream entrada = new DataInputStream(socket.getInputStream());
                    DataOutputStream saida = new DataOutputStream(socket.getOutputStream())
            ) {
                boolean manterConexao = true;

                // Loop para suportar conexão persistente [cite: 29]
                while (manterConexao) {
                    // --- 1. LEITURA DO PROTOCOLO ---
                    // Espera o cliente enviar o número da mensagem desejada
                    int numeroMsg = entrada.readInt();
                    // Espera o cliente enviar a flag de persistência
                    boolean fecharDepois = entrada.readBoolean();

                    // --- 2. PROCESSAMENTO ---
                    String resposta = obterMensagem(numeroMsg);

                    // --- 3. FORMATAÇÃO (Tamanho fixo) ---
                    // Formata a string para ter exatamente 100 caracteres (padding com espaços) [cite: 26, 39]
                    String respostaFormatada = String.format("%-100s", resposta);
                    // Garante que não ultrapasse 100 caracteres
                    if (respostaFormatada.length() > 100) {
                        respostaFormatada = respostaFormatada.substring(0, 100);
                    }

                    // --- 4. RESPOSTA ---
                    saida.writeUTF(respostaFormatada);
                    saida.flush(); // Garante o envio imediato

                    // --- 5. CONTROLE DE CONEXÃO ---
                    // Se o cliente solicitou fechar, encerra o loop [cite: 32]
                    if (fecharDepois) {
                        manterConexao = false;
                        System.out.println("Cliente solicitou encerramento. Fechando conexão.");
                    }
                }
            } catch (EOFException e) {
                System.out.println("Cliente desconectou abruptamente.");
            } catch (IOException e) {
                System.err.println("Erro na comunicação com o cliente: " + e.getMessage());
            } finally {
                // Garante o fechamento do socket ao sair do loop
                try {
                    socket.close();
                } catch (IOException e) {
                    // Ignora erro no fechamento
                }
            }
        }

        /**
         * Busca a mensagem solicitada ou gera uma mensagem de erro.
         * * @param numero O índice da mensagem solicitada (1 a M) ou 0 para aleatória.
         * @return A mensagem correspondente ou texto de erro.
         */
        private String obterMensagem(int numero) {
            int total = mensagens.size();

            // Regra: Se 0, escolhe aleatoriamente [cite: 19, 20]
            if (numero == 0) {
                return mensagens.get(new Random().nextInt(total));
            }

            // Regra: Validação de intervalo [cite: 21]
            if (numero < 0 || numero > total) {
                return "ERRO: Numero invalido. Faixa valida de 0 a " + total;
            }

            // Ajusta índice (Cliente pede 1, Array começa em 0)
            return mensagens.get(numero - 1);
        }
    }
}