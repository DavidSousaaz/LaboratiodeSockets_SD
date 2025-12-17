import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Cliente {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("localhost", 12345);

            DataOutputStream saida = new DataOutputStream(socket.getOutputStream());
            DataInputStream entrada = new DataInputStream(socket.getInputStream());
            Scanner teclado = new Scanner(System.in);

            boolean continuar = true;

            while (continuar) {
                System.out.print("Digite o numero da mensagem (0=Aleatoria): ");
                int numero = teclado.nextInt();

                System.out.print("Deseja encerrar a conexao apos receber? (1=Sim, 2=Nao): ");
                int opcao = teclado.nextInt();
                boolean fecharConexao = (opcao == 1);

                saida.writeInt(numero);
                saida.writeBoolean(fecharConexao);

                String resposta = entrada.readUTF();
                System.out.println("SERVIDOR RESPONDEU: [" + resposta.trim() + "]");

                if (fecharConexao) {
                    continuar = false;
                }
            }

            socket.close();
            System.out.println("Aplicação encerrada.");

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}