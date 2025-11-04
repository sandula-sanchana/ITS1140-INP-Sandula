package edu.ijse.multi_client_chat_roomsandula;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Server {
    static ServerSocket serverSocket;
    static ArrayList<Socket> clients = new ArrayList<>();

    public static void main(String[] args) {
        try {
            serverSocket=new ServerSocket(5000);
            System.out.println("Server Started on port 5000");
            new Thread(()->{
                while(true){
                    try {
                        Socket socket=serverSocket.accept();
                        clients.add(socket);
                        System.out.println("Client Connected : user "+clients.size());
                        ClientHandler clientHandler=new ClientHandler(socket);
                        new Thread(clientHandler).start();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }).start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static synchronized void messageBroadcaster(String type,String username,String message,Socket socket){
          synchronized (clients){
              for (Socket client : clients) {
                  if(!socket.equals(client)){
                      try {
                          DataOutputStream dataOutputStream=new DataOutputStream(client.getOutputStream());
                          dataOutputStream.writeUTF(type);
                          dataOutputStream.writeUTF(username);
                          dataOutputStream.writeUTF(message);
                          System.out.println(username + " said : " + message);
                          dataOutputStream.flush();
                      } catch (IOException e) {
                          throw new RuntimeException(e);
                      }
                  }
              }
          }
    }

    public static synchronized void removeClients(Socket socket){
        synchronized (clients){
            for (Socket client : clients) {
                if(socket.equals(client)){
                    clients.remove(client);
                }
            }
        }
    }




}
