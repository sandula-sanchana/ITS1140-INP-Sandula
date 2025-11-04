package edu.ijse.multi_client_chat_roomsandula.controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.URL;
import java.util.ResourceBundle;


public class ClientController implements Initializable {
    public Button sendBUttonID;
    public Button usernameBTNid;
    public Button buttonLOGoutID;
    DataInputStream dataInputStream;
    DataOutputStream dataOutputStream;
    Socket socket;

    @FXML
    private TextArea textArea;

    @FXML
    private TextField textField;

    @FXML
    private TextField username;

    String u_name;

    @FXML
    void connect(ActionEvent event) {//set username
        String type="USERNAME";
        u_name=username.getText().trim();
        try {
            dataOutputStream.writeUTF(type);
            dataOutputStream.writeUTF(u_name);
            dataOutputStream.flush();
            usernameBTNid.setText("CONNECTED");
            sendBUttonID.setDisable(false);//enable send button
            buttonLOGoutID.setDisable(false);//enable send button after set a username
            new Alert(Alert.AlertType.INFORMATION,"USERNAME : "+u_name+" connected Successfully").show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    void send(ActionEvent event) {// send massages
       String type="TEXT";
       if(username.getText().trim().isEmpty()){
           Alert alert = new Alert(Alert.AlertType.INFORMATION);
           alert.setTitle("SET A USERNAME FIRST");//alert
       }
       String message=textField.getText().trim();
        try {
            dataOutputStream.writeUTF(type);
            dataOutputStream.writeUTF(u_name);
            dataOutputStream.writeUTF(message);
            dataOutputStream.flush();
            Platform.runLater(()->{
                textArea.appendText(u_name+" (ME)"+" : "+message+"\n");//append text to the text area
            });
            textField.clear();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
            socket=new Socket("localhost",5000);//connecting to the server on localhost:5000
            dataInputStream = new DataInputStream(socket.getInputStream());//initializing dis and dos
            dataOutputStream = new DataOutputStream(socket.getOutputStream());
            sendBUttonID.setDisable(true);
            buttonLOGoutID.setDisable(true);

            new Thread(()->{
                while(true){
                    try {
                        String type=dataInputStream.readUTF();
                        if(type.equalsIgnoreCase("TEXT")){
                            String clientID=dataInputStream.readUTF();
                            String message=dataInputStream.readUTF();
                            if(message.equalsIgnoreCase("EXIT")){// exit
                                Platform.runLater(()->{
                                    textArea.appendText(clientID +" : "+"has left.."+ "\n");
                                });
                            }else {
                                Platform.runLater(()->{

                                    textArea.appendText(clientID +" : "+message+"\n");
                                });
                            }

                        }
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }

                }
            }).start();
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error connecting to the server on localhost:5000");
            throw new RuntimeException(e);
        }

    }

    public void BTNLOGout(ActionEvent actionEvent) {// log out button
        String typeE="TEXT";
        String message="EXIT";
        try {
            dataOutputStream.writeUTF(typeE);
            dataOutputStream.writeUTF(u_name);
            dataOutputStream.writeUTF(message);
            dataOutputStream.flush();
            textField.clear();
            sendBUttonID.setDisable(true);//disable send button
            sendBUttonID.setText("EXIT");
            Platform.runLater(()->{
               textArea.appendText("exited"+"\n");
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
