import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.util.*;

public class Main {

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // HOME PAGE
        server.createContext("/", exchange -> {
            String response = "<html><body style='font-family:Arial'>" +

                    "<h2>Register for Event</h2>" +
                    "<form action='/register' method='post'>" +
                    "Name: <input type='text' name='name'><br><br>" +
                    "Email: <input type='text' name='email'><br><br>" +
                    "<input type='submit' value='Register'>" +
                    "</form>" +

                    "<br><a href='/users'>View Users</a><br><br>" +

                    "<h2>Create Event</h2>" +
                    "<form action='/createEvent' method='post'>" +
                    "Event Name: <input type='text' name='eventName'><br><br>" +
                    "Date: <input type='text' name='date'><br><br>" +
                    "<input type='submit' value='Create Event'>" +
                    "</form>" +

                    "<br><a href='/events'>View Events</a>" +

                    "</body></html>";

            exchange.sendResponseHeaders(200, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        });

        // REGISTER USER
        server.createContext("/register", exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(exchange.getRequestBody()));

                String data = reader.readLine();

                String[] params = data.split("&");
                String name = params[0].split("=")[1];
                String email = params[1].split("=")[1];

                name = URLDecoder.decode(name, "UTF-8");
                email = URLDecoder.decode(email, "UTF-8");

                String userData = name + " - " + email;

                // SAVE TO FILE
                FileWriter fw = new FileWriter("users.txt", true);
                fw.write(userData + "\n");
                fw.close();

                String response = "<html><body>" +
                        "<h2 style='color:green'>User Registered Successfully</h2>" +
                        "<a href='/'>Go Back</a>" +
                        "</body></html>";

                exchange.sendResponseHeaders(200, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        });

        // VIEW USERS
        server.createContext("/users", exchange -> {

            StringBuilder response = new StringBuilder();
            response.append("<html><body><h2>Registered Users</h2>");

            try {
                BufferedReader br = new BufferedReader(new FileReader("users.txt"));
                String line;

                while ((line = br.readLine()) != null) {
                    response.append("<p>").append(line).append("</p>");
                }

                br.close();
            } catch (Exception e) {
                response.append("<p>No users found</p>");
            }

            response.append("<br><a href='/'>Go Back</a></body></html>");

            exchange.sendResponseHeaders(200, response.toString().length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.toString().getBytes());
            os.close();
        });

        // CREATE EVENT
        server.createContext("/createEvent", exchange -> {

            if ("POST".equals(exchange.getRequestMethod())) {

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(exchange.getRequestBody()));

                String data = reader.readLine();

                String[] params = data.split("&");
                String eventName = params[0].split("=")[1];
                String date = params[1].split("=")[1];

                eventName = URLDecoder.decode(eventName, "UTF-8");
                date = URLDecoder.decode(date, "UTF-8");

                String eventData = eventName + " - " + date;

                FileWriter fw = new FileWriter("events.txt", true);
                fw.write(eventData + "\n");
                fw.close();

                String response = "<html><body>" +
                        "<h2 style='color:blue'>Event Created Successfully</h2>" +
                        "<a href='/'>Go Back</a>" +
                        "</body></html>";

                exchange.sendResponseHeaders(200, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        });

        // VIEW EVENTS
        server.createContext("/events", exchange -> {

            StringBuilder response = new StringBuilder();
            response.append("<html><body><h2>All Events</h2>");

            try {
                BufferedReader br = new BufferedReader(new FileReader("events.txt"));
                String line;

                while ((line = br.readLine()) != null) {
                    response.append("<p>").append(line).append("</p>");
                }

                br.close();
            } catch (Exception e) {
                response.append("<p>No events found</p>");
            }

            response.append("<br><a href='/'>Go Back</a></body></html>");

            exchange.sendResponseHeaders(200, response.toString().length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.toString().getBytes());
            os.close();
        });

        server.setExecutor(null);
        server.start();

        System.out.println("Server started at http://localhost:8080");
    }
}