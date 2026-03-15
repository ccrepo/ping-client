package com.ping;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.InetAddress;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class PingClient {

  public static void main(String[] args) {

    PingClient server = new PingClient();

    if (args.length != 2 && args.length != 3) {

      System.err.println("help: (<hostname>|<ip-address>) <port> [<count>]. count defaults to 1. count 0 is loop.");

      return;
    }

    String arg1 = args[0];

    if (!arg1.matches("^[A-Za-z1-9.-][A-Za-z1-9.-]*$")) {

      System.err.println("argument (<hostname>|<ip-address>) is invalid - should only contain a-z, '-'', '.' and 0-9.");

      return;
    }

    String hostname = arg1;

    String arg2 = args[1];

    if (!arg2.matches("^[1-9][0-9]*$")) {

      System.err.println("argument <port> is not a number.");

      return;
    }

    int count = 1;

    try {

      int port = Integer.parseInt(arg2);

      if (args.length == 3) {
    
        String arg3 = args[2];
    
        if (!arg3.matches("^[1-9][0-9]*$") && !arg3.equals("0")) {

          System.err.println("argument <count> is not a number.");

          return;
        }

        count = Integer.parseInt(arg3);
      }
    
      server.service(hostname, port, count);

    } catch (Exception e) {

      System.err.println("error: " + e.getMessage());

      e.printStackTrace();
    }
  }

  public PingClient() {

  }

  public void service(String hostname, int port, int count) {

    int i = 1;

    while (i <= count || count == 0) {

      if (i > 1) {

        sleep(60000);
      }
      
      service(hostname, port, count, i);

      i++;
    }
  }

  public void service(String hostname, int port, int count, int i) {

    try {

      StringBuilder buffer = new StringBuilder();
      buffer.append("http://");
      buffer.append(hostname);
      buffer.append(":");
      buffer.append(port);
      buffer.append("/");
      buffer.append(_pid);
      buffer.append("/");
      buffer.append(i);

      System.out.println("[" + _pid + "] request[" + i + "]: " + buffer.toString());

      HttpRequest request = HttpRequest.newBuilder()
      .uri(URI.create(buffer.toString()))
      .GET()
      .setHeader("User-Agent", PingClient.class.getSimpleName())
      .setHeader("Content-Type", "text/plain")
      .setHeader("Accept", "text/plain,")
      .build();

      HttpResponse<String> response = _client.send(request, HttpResponse.BodyHandlers.ofString());

      System.out.println("[" + _pid + "] response[" + i + "]: " + response.statusCode() + " " + response.body());

    } catch (Exception e) {

      System.err.println("error: " + e.getMessage());

      e.printStackTrace();
    }
  }

  public static void sleep(int ms) {
  
    try {

      Thread.sleep(ms);

    } catch (Exception e) {

      System.err.println(e.getMessage());

      e.printStackTrace();
    } 
  }

  private final HttpClient _client = HttpClient.newBuilder()
  .version(HttpClient.Version.HTTP_2)
  .connectTimeout(Duration.ofSeconds(10))
  .build();    

  private final static String _pid = Long.toString(ProcessHandle.current().pid());
}
 