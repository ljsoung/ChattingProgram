package socket;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class Session implements Runnable{

    private Socket socket;
    private SessionManager sessionManager;
    private DataInputStream input;
    private DataOutputStream output;
    private boolean closed;
    private String userName;

    public Session(Socket socket, SessionManager sessionManager) throws IOException {
        this.socket = socket;
        this.sessionManager = sessionManager;
        this.input = new DataInputStream(socket.getInputStream());
        this.output = new DataOutputStream(socket.getOutputStream());
        this.sessionManager.add(this);

    }

    @Override
    public void run() {
            try {
                while (true) {
                    String message = input.readUTF();
                    messageHandler(message);
                }
            } catch (IOException e) {
                System.out.println("[" + userName + "] 연결 종료됨: " + e.getMessage());
            } finally {
                close(); // 세션 정리
            }

    }

    public String getUserName(){
        return userName;
    }

    public DataOutputStream getOutput(){
        return output;
    }

    private void setUserName(String userName){
        try{
            output.writeUTF("userName 설정 완료 : " + userName);
            getHelpMessage();
            System.out.println("userName 설정 완료 : "  + userName);
            this.userName = userName;
        } catch (IOException e) {
            System.out.println("userName 설정 중 오류 발생" + e.getMessage());
        }
    }

    private void messageHandler(String message) throws IOException {
        if (message.equals("/users")){ // 완료
            sessionManager.printUsersAll(this);
            return;
        } else if (message.equals("/help")) { // 완료
            getHelpMessage();
            return;
        } else if (message.equals("/exit")) { // 완료
            close();
            return;
        }
        String[] split = message.split("\\|", 2);
        switch (split[0]){
            case "/join": // 완료
                setUserName(split[1]);
                break;
            case "/message":
                sessionManager.sendMessage(this, split[1]);
                break;
            case "/change": // 완료
                changeUserName(split[1]);
                break;
            default:
                output.writeUTF("알 수 없는 명령어입니다: " + split[0]);
        }
    }

    private void getHelpMessage() {
        try{
            System.out.println();
            output.writeUTF("채팅방에 오신 걸 환영합니다! 명령어는 다음과 같습니다. " +
                    "메시지 /message|{내용}\n" +
                    "이름 변경 /change|{name}\n" +
                    "전체 사용자 /users\n" +
                    "명령어 다시보기 /help\n" +
                    "종료 /exit\n");
        } catch (IOException e){
            System.out.println("userName 설정 중 오류 발생" + e.getMessage());
        }
    }

    private void changeUserName(String userName) {
        try{
            System.out.println();
            output.writeUTF("userName 변경 완료 : " + userName);
            System.out.println("userName 변경 완료 : " + userName);
            this.userName = userName;
        } catch (IOException e) {
            System.out.println("userName 변경 중 오류 발생 + " + e.getMessage());
        }
    }

    public void close() {
        if (closed) return;
        closed = true;
        try {
            if (input != null) input.close();
            if (output != null) output.close();
            if (socket != null && !socket.isClosed()) socket.close();
            sessionManager.remove(this);
            System.out.println(userName + " 세션 종료 완료");
        } catch (IOException e) {
            System.out.println("세션 종료 중 오류 발생: " + e.getMessage());
        }
    }
}
