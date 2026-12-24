package mypack;

import java.util.*;
public class Book {
 
    private String bookId;
    private String title;
    private String author;
    private String category;
    private int year;
    private int totalQty;
    private int availableQty;
//set
    public void setBookId(String bookId) {
        this.bookId = bookId.trim().toUpperCase();
    }
    public void setTitle(String title){
        this.title=title.trim();
    }
    public void setAuthor(String author) {
        this.author = author.trim();
    }
    public void setCategory(String category) {
        this.category = category.trim();
    }
    public void setYear(int year) {
        this.year = year;
    }
    public void setTotalQty(int totalQty) {
        this.totalQty = totalQty;
    }
    public void setAvailableQty(int availableQty) {
        this.availableQty = availableQty;
    }
//get
    public String getBookId(){
        return this.bookId;
    }
    public String getTitle() {
        return title;
    }
    public String getAuthor() {
        return author;
    }
    public String getCategory() {
        return category;
    }
    public int getYear() {
        return year;
    }
    public int getTotalQty() {
        return totalQty;
    }
    public int getAvailableQty() {
        return availableQty;
    }
//khoitao
    public Book(){

    }
    public Book(String bookId, String title, String author, String category,int year,int totalQty){
        this.setBookId(bookId);
        this.setTitle(title);
        this.setAuthor(author);
        this.setCategory(category);
        this.setYear(year);
        this.setTotalQty(totalQty);
        this.setAvailableQty(totalQty);   
    }
    public Book(String bookId, String title, String author, String category,int year,int totalQty, int availableQty){
        this.setBookId(bookId);
        this.setTitle(title);
        this.setAuthor(author);
        this.setCategory(category);
        this.setYear(year);
        this.setTotalQty(totalQty);
        this.setAvailableQty(availableQty);
    }
//Ham
    public String toString() {
        return getBookId() + " | " + getTitle() + " | " + getAuthor() + " | " + getCategory() + " | " + getYear() + " | " + getAvailableQty() + "/" + getTotalQty();
    }
    public static String csv(String s){
        if(s==null){
            return "";
        }
        if(s.contains(",")|| s.contains("\"")){
            s = s.replace("\"", "\"\"");
            return "\"" + s + "\"";
        }
        return s;
    }
    public String toCsvLine(){
        return csv(this.getBookId())+","+csv(getTitle())+","+csv(this.getAuthor())+","+csv(getCategory())+","+getYear()+","+this.getTotalQty()+","+getAvailableQty();
    }
    public static Book fromCsvLine(String line){
        if(line==null){
            return null;
        }

        List<String> parts= new ArrayList<>();
        StringBuilder cur= new StringBuilder();
        boolean inQuotes= false;

        for(int i=0;i<line.length();i++){
            char c= line.charAt(i);

            if(inQuotes){
                if(c=='"'){
                    if(i+1<line.length() && line.charAt(i+1)=='"'){
                        cur.append('"');
                        i++;
                    }
                    else{
                        inQuotes=false;
                    }
                }
                else{
                    cur.append(c);
                }
            }
            else{
                if(c=='"'){
                    inQuotes=true;
                }
                else if(c==','){
                    parts.add(cur.toString());
                    cur.setLength(0);
                }
                else{
                    cur.append(c);
                }   
            }
        }
        parts.add(cur.toString());
        if(parts.size()!= 7) {
            return null;
        }
        try{
            int year= Integer.parseInt(parts.get(4).trim());
            int total= Integer.parseInt(parts.get(5).trim());
            int available= Integer.parseInt(parts.get(6).trim());
            return new Book(parts.get(0), parts.get(1), parts.get(2), parts.get(3), year, total, available);
        }
        catch (NumberFormatException e){
            return null;
        }

    }


}
