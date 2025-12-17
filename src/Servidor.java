import java.io.*;
import java.net.*;
import java.util.*;

public class Servidor {
    private static final int PORTA = 12345;
    private static List<String> mensagens = new ArrayList<>();

    public static void main(String[] args) {
        carregarMensagens();

        try (ServerSocket serverSocket = new ServerSocket(PORTA)) {
            System.out.println("Servidor rodando na porta " + PORTA);

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Cliente conectado: " + socket.getInetAddress());

                new Thread(new TratarCliente(socket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void carregarMensagens() {
        try (BufferedReader reader = new BufferedReader(new FileReader("mensagens.txt"))) {
            int qtd = Integer.parseInt(reader.readLine());
            for (int i = 0; i < qtd; i++) {
                mensagens.add(reader.readLine());
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler mensagens.txt: " + e.getMessage());
        }
    }

    private static class TratarCliente implements Runnable {
        private Socket socket;

        public TratarCliente(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (
                    DataInputStream entrada = new DataInputStream(socket.getInputStream());
                    DataOutputStream saida = new DataOutputStream(socket.getOutputStream())
            ) {
                boolean manterConexao = true;

                while (manterConexao) {
                    int numeroMsg = entrada.readInt();
                    boolean fecharDepois = entrada.readBoolean();

                    String resposta = obterMensagem(numeroMsg);

                    String respostaFormatada = String.format("%-100s", resposta);
                    if (respostaFormatada.length() > 100) {
                        respostaFormatada = respostaFormatada.substring(0, 100);
                    }

                    saida.writeUTF(respostaFormatada);

                    if (fecharDepois) {
                        manterConexao = false;
                        System.out.println("Finalizando conexão com cliente.");
                    }
                }
            } catch (Exception e) {
                System.out.println("Cliente desconectou.");
            }
        }

        private String obterMensagem(int numero) {
            int total = mensagens.size();
            if (numero == 0) {
                return mensagens.get(new Random().nextInt(total));
            }

            if (numero < 0 || numero > total) {
                return "ERRO: Numero invalido (Use 0 a " + total + ")";
            }

            return mensagens.get(numero - 1);
        }
    }
}