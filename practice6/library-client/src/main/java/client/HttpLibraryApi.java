package client;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import tools.jackson.databind.json.JsonMapper;
public class HttpLibraryApi implements LibraryApi {
 private final URI base;
 private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
 private final JsonMapper json=JsonMapper.builder().build();
 public HttpLibraryApi(String address){
  base=URI.create(address.replaceAll("/+$", ""));
  if(!List.of("http","https").contains(base.getScheme()) || base.getHost()==null || base.getUserInfo()!=null || base.getQuery()!=null || base.getFragment()!=null || !(base.getPath().isEmpty() || base.getPath().equals("/"))) throw new IllegalArgumentException("Адрес: http://localhost:8080, без пути и параметров");
 }
 private String request(String method,String path,Object body) throws Exception {
  var builder=HttpRequest.newBuilder(URI.create(base.toString()+path)).timeout(Duration.ofSeconds(5)).header("Accept","application/json");
  if(method.equals("GET")) builder.GET();
  else builder.header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(body==null?"{}":json.writeValueAsString(body),StandardCharsets.UTF_8));
  HttpResponse<String> response;
  try {response=http.send(builder.build(),HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));}
  catch(HttpTimeoutException e){throw new java.io.IOException("Время ожидания истекло. Обновите данные перед повторной выдачей или возвратом.",e);}
  catch(java.io.IOException e){throw new java.io.IOException("Сервер недоступен. Проверьте запуск и адрес.",e);}
  if(response.statusCode()<200 || response.statusCode()>=300){
   String message="Ошибка HTTP "+response.statusCode();
   try {var node=json.readTree(response.body());if(node.has("message"))message=node.get("message").asText();}catch(Exception ignored){}
   throw new java.io.IOException(message);
  }
  return response.body();
 }

 public List<Book> books(String title) throws Exception {
  String path = "/api/books";

  if (title != null && !title.isBlank()) {
   String encodedTitle = URLEncoder.encode(
           title.trim(),
           StandardCharsets.UTF_8
   );

   path += "?title=" + encodedTitle;
  }

  return Arrays.asList(
          json.readValue(
                  request("GET", path, null),
                  Book[].class
          )
  );
 }

 public List<Reader> readers() throws Exception {return Arrays.asList(json.readValue(request("GET","/api/readers",null),Reader[].class));}
 public List<Loan> loans() throws Exception {return Arrays.asList(json.readValue(request("GET","/api/loans",null),Loan[].class));}
 public void lend(long bookId, long readerId) throws Exception {
  Map<String, Long> body = new HashMap<>();

  body.put("bookId", bookId);
  body.put("readerId", readerId);

  request("POST", "/api/loans", body);
 }
 public void giveBack(long bookId) throws Exception {
  String path = "/api/books/" + bookId + "/return";

  request("POST", path, null);
 }
}
