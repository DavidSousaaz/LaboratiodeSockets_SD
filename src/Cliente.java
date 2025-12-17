import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * Cliente para o serviço de mensagens distribuído.
 * <p>
 * Responsável por:
 * 1. Conectar ao servidor via TCP.
 * 2. Interagir com o usuário para obter os dados da requisição.
 * 3. Enviar a requisição conforme o protocolo definido.
 * 4. Exibir a resposta recebida.
 * </p>
 * * @author David Rodrigues Sousa
 * * @author Matheus Rafael Almeida de Andrade
 */
public class Cliente {

    /**
     * Método principal do cliente.
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        // Configurações de conexão
        String host = "localhost";
        int porta = 12345;

        try {
            System.out.println("Tentando conectar ao servidor em " + host + ":" + porta);

            // Estabelece a conexão com o servidor
            Socket socket = new Socket(host, porta);

            // Streams para comunicação
            DataOutputStream saida = new DataOutputStream(socket.getOutputStream());
            DataInputStream entrada = new DataInputStream(socket.getInputStream());
            Scanner teclado = new Scanner(System.in);

            boolean continuar = true;

            // Loop de interação com o usuário
            while (continuar) {
                // --- INTERFACE COM USUÁRIO ---
                System.out.println("\n--- Nova Requisição ---");
                System.out.print("Digite o numero da mensagem (0 para aleatoria): ");
                int numero = teclado.nextInt();

                System.out.print("Deseja encerrar a conexao apos receber? (1=Sim, 2=Nao): ");
                int opcao = teclado.nextInt();

                // Converte a opção do usuário para o booleano do protocolo
                boolean fecharConexao = (opcao == 1);

                // --- ENVIO DO PROTOCOLO ---
                // Envia o número da mensagem [cite: 17]
                saida.writeInt(numero);
                // Envia a informação se a conexão deve ser encerrada [cite: 32]
                saida.writeBoolean(fecharConexao);
                saida.flush();

                // --- RECEBIMENTO DA RESPOSTA ---
                // Lê a resposta de tamanho fixo enviada pelo servidor
                String resposta = entrada.readUTF();
                System.out.println("SERVIDOR RESPONDEU: [" + resposta.trim() + "]");

                // --- LÓGICA DE CONTROLE ---
                // Se o usuário pediu para fechar, encerra o loop localmente [cite: 31]
                if (fecharConexao) {
                    continuar = false;
                    System.out.println("Encerrando aplicação cliente...");
                }
            }

            // Fecha recursos
            socket.close();
            teclado.close();

        } catch (UnknownHostException e) {
            System.err.println("Servidor não encontrado: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Erro de I/O: " + e.getMessage());
        }
    }
}