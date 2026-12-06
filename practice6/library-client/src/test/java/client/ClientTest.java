package client;
import org.junit.jupiter.api.*;
import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;
class ClientTest {
 HttpServer server;HttpLibraryApi api;AtomicReference<String> path=new AtomicReference<>(),body=new AtomicReference<>(),method=new AtomicReference<>();
 @BeforeEach void start() throws Exception {
  server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
  server.createContext("/api",e->{path.set(e.getRequestURI().toString());method.set(e.getRequestMethod());body.set(new String(e.getRequestBody().readAllBytes(),StandardCharsets.UTF_8));byte[] data="[]".getBytes(StandardCharsets.UTF_8);e.sendResponseHeaders(200,data.length);e.getResponseBody().write(data);e.close();});server.start();
  api=new HttpLibraryApi("http://127.0.0.1:"+server.getAddress().getPort());
 }
 @AfterEach void stop(){server.stop(0);}
 @Test void list() throws Exception {assertTrue(api.books("").isEmpty());assertEquals("/api/books",path.get());assertEquals("GET",method.get());}
 @Test void c1Search() throws Exception {api.books(" Море & небо ");assertEquals("/api/books?title="+URLEncoder.encode("Море & небо",StandardCharsets.UTF_8),path.get());}
 @Test void c2Lend() throws Exception {api.lend(7,9);assertEquals("POST",method.get());assertEquals("/api/loans",path.get());var json=tools.jackson.databind.json.JsonMapper.builder().build().readTree(body.get());assertEquals(7,json.get("bookId").asInt());assertEquals(9,json.get("readerId").asInt());}
 @Test void c3Return() throws Exception {api.giveBack(7);assertEquals("POST",method.get());assertEquals("/api/books/7/return",path.get());}
 @Test void invalidAddress(){assertThrows(IllegalArgumentException.class,()->new HttpLibraryApi("file:///tmp/test"));assertThrows(IllegalArgumentException.class,()->new HttpLibraryApi("http://localhost:8080/api"));}
}
