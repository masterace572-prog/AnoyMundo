/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.util.Log
 */
package top.bienvenido.mundo.common.initialize;

import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import top.bienvenido.mundo.common.initialize.Sm3;

public final class OfflineActivationServer {
    private static final String Password = "111111";
    private static final String Message = "Offline activation";
    private static ServerSocket Server;

    private OfflineActivationServer() {
    }

    public static synchronized String GetUrl() {
        if (Server != null && !Server.isClosed()) {
            return "http://127.0.0.1:" + Server.getLocalPort();
        }
        try {
            ServerSocket serverSocket = new ServerSocket();
            serverSocket.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0));
            Server = serverSocket;
            Thread thread = new Thread(() -> OfflineActivationServer.Serve(serverSocket), "MundoOfflineActivation");
            thread.setDaemon(true);
            thread.start();
            Log.i((String)"MundoOffline", (String)("Bound loopback port " + serverSocket.getLocalPort()));
            return "http://127.0.0.1:" + serverSocket.getLocalPort();
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Loopback activation server unavailable", iOException);
        }
    }

    private static void Serve(ServerSocket serverSocket) {
        while (!serverSocket.isClosed()) {
            try {
                Socket socket = serverSocket.accept();
                try {
                    socket.setSoTimeout(5000);
                    OfflineActivationServer.Handle(socket);
                }
                finally {
                    if (socket == null) continue;
                    socket.close();
                }
            }
            catch (IOException iOException) {
                if (serverSocket.isClosed()) continue;
                Log.w((String)"MundoOffline", (String)"Activation request failed", (Throwable)iOException);
            }
        }
    }

    private static void Handle(Socket socket) throws IOException {
        InputStream inputStream = socket.getInputStream();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        int n = 0;
        int n2 = 0;
        while (byteArrayOutputStream.size() < 16384) {
            int n3 = inputStream.read();
            if (n3 < 0) {
                return;
            }
            byteArrayOutputStream.write(n3);
            if ((n2 = n3 == "\r\n\r\n".charAt(n2) ? n2 + 1 : (n3 == 13 ? 1 : 0)) != 4) continue;
            break;
        }
        if (n2 != 4) {
            return;
        }
        String[] stringArray = byteArrayOutputStream.toString("ISO-8859-1").split("\r\n");
        if (stringArray.length == 0 || !stringArray[0].startsWith("POST / ")) {
            return;
        }
        for (String string : stringArray) {
            if (!string.regionMatches(true, 0, "Content-Length:", 0, 15)) continue;
            try {
                n = Integer.parseInt(string.substring(15).trim());
            }
            catch (NumberFormatException string2) {
                return;
            }
        }
        if (n < 0 || n > 32768) {
            return;
        }
        byte[] byArray = new byte[2048];
        while (n > 0) {
            int outputStream = inputStream.read(byArray, 0, Math.min(byArray.length, n));
            if (outputStream < 0) {
                return;
            }
            n -= outputStream;
        }
        OutputStream outputStream = socket.getOutputStream();
        long l = System.currentTimeMillis() / 1000L;
        String string = Sm3.Digest(l + "111111Offline activationsalty_zfork.com");
        byte[] byArray2 = ("{\"status\":1,\"agentPwd\":\"111111\",\"msg\":\"Offline activation\",\"DataSummary\":\"" + string + "\"}").getBytes(StandardCharsets.UTF_8);
        String string3 = "HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: " + byArray2.length + "\r\nConnection: close\r\n\r\n";
        outputStream.write(string3.getBytes(StandardCharsets.US_ASCII));
        outputStream.write(byArray2);
        outputStream.flush();
        Log.i((String)"MundoOffline", (String)"Served local activation response");
    }
}

