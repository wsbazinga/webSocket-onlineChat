package org.example.ws;

import com.alibaba.fastjson.JSON;
import org.example.config.HttpSessionConfig;
import org.example.util.MessageUtils;
import org.example.ws.pojo.Message;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpSession;
import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint(value = "/chat", configurator = HttpSessionConfig.class)
@Component
public class ChatEndPoint {

    private HttpSession httpSession;
    private static final Map<String, Session> onlineUsers = new ConcurrentHashMap<>();

    /**
     * 建立websocket连接后，被调用
     * @param session
     */
    @OnOpen
    public void onOpen(Session session, EndpointConfig config){
        this.httpSession = (HttpSession) config.getUserProperties().get(HttpSession.class.getName());
        String user = (String) this.httpSession.getAttribute("user");
        onlineUsers.put(user, session);

        // 消息广播
        String message = MessageUtils.getMessage(true, null, getFriends());
        broadcastAllUsers(message);
    }

    private Set getFriends() {
        Set<String> keySet = onlineUsers.keySet();
        return keySet;
    }
    
    public void broadcastAllUsers(String message){
        try {
            //遍历最上面定义的onlineUsers对象的数据
            Set<Map.Entry<String, Session>> entries = onlineUsers.entrySet();
            for (Map.Entry<String, Session> entry : entries) {
                //获取到所有用户对应的session对象
                Session session = entry.getValue();
                //发送消息，getBasicRemote().sendText()方法是官方写好的。getBasicRemote表示同步的消息
                session.getBasicRemote().sendText(message);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 私聊：浏览器发送消息到服务端，该方法被调用。
     * @param message
     */
    @OnMessage
    public void onMessage(String message){
        Message msg = JSON.parseObject(message, Message.class);
        // 目的用户
        String toName = msg.getToName();
        String messageTemp = msg.getMessage();

        // 找到toName 对应的session
        Session session = onlineUsers.get(toName);
        // 当前登录的用户
        String user = (String) this.httpSession.getAttribute("user");
        // 封装消息
        String msgString = MessageUtils.getMessage(false, user, messageTemp);
        try {
            session.getBasicRemote().sendText(msgString);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 断开 websocket 连接时被调用
     * @param session
     */
    @OnClose
    public void onClose(Session session) {
        //1,从onlineUsers中删除当前用户的session对象，表示当前用户下线了
        String user = (String) this.httpSession.getAttribute("user");
        onlineUsers.remove(user);
        //2,通知其他所有的用户，当前用户下线了
        String message = MessageUtils.getMessage(true,null, getFriends());
        broadcastAllUsers(message);
    }

}
