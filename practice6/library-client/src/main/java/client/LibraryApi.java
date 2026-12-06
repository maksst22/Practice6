package client;
import java.util.List;
public interface LibraryApi {
 record Book(long id,String title,String author,int year){}
 record Reader(long id,String name){public String toString(){return name;}}
 record Loan(String bookTitle,String readerName,String loanDate){}
 List<Book> books(String title) throws Exception;
 List<Reader> readers() throws Exception;
 List<Loan> loans() throws Exception;
 void lend(long bookId,long readerId) throws Exception;
 void giveBack(long bookId) throws Exception;
}
