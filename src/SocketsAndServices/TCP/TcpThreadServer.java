package SocketsAndServices.TCP;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TcpThreadServer extends Thread {
    private Socket clientSocket;
    private Scanner sc = new Scanner(System.in);
    private TCPSecretNum secretNum = new TCPSecretNum(1000);

    public TcpThreadServer(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    public void run() {
        boolean farewellMessage=false;
        String clientMessage = "0";
        BufferedReader in=null;
        PrintStream out=null;
        try {
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            out= new PrintStream(clientSocket.getOutputStream());
            System.out.println("Canals d'e/s establerts...");
            do{
                //processem el missatge del client i generem la resposta. Si
                //clientMessage és buida generarem el missatge de benvinguda
                //clientMessage = in.read();
                String dataToSend = (processData(clientMessage));
                out.println(dataToSend);
                out.flush();
                clientMessage=in.readLine();
                farewellMessage = isFarewellMessage(clientMessage);
            }while(!farewellMessage);
        } catch (IOException ex) {
            Logger.getLogger(TcpSocketServer.class.getName()).log(Level.SEVERE, null, ex);
        }
        closeClient(clientSocket);

    }

    private String processData(String data) {
        if (Integer.parseInt(data) == 0) {
            return String.valueOf(-1);
        } else {
            return String.valueOf(secretNum.comprova(Integer.parseInt(data)));
        }
    }

    private boolean isFarewellMessage(String msg) {
        return Integer.parseInt(msg) == -1;
    }

    private void closeClient(Socket clientSocket){
        //si falla el tancament no podem fer gaire cosa, només enregistrar
        //el problema
        try {
            //tancament de tots els recursos
            if(clientSocket!=null && !clientSocket.isClosed()){
                if(!clientSocket.isInputShutdown()){
                    clientSocket.shutdownInput();
                }
                if(!clientSocket.isOutputShutdown()){
                    clientSocket.shutdownOutput();
                }
                clientSocket.close();
            }
        } catch (IOException ex) {
            //enregistrem l'error amb un objecte Logger
            Logger.getLogger(TcpSocketServer.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

}
