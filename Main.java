import java.util.*;
interface ICommand {
    void execute();
    void undo();
}
class Light {
    public void on() { System.out.println("Свет включен"); }
    public void off() { System.out.println("Свет выключен"); }
}
class AirConditioner {
    public void on() { System.out.println("Кондиционер включен"); }
    public void off() { System.out.println("Кондиционер выключен"); }
}
class TV {
    public void on() { System.out.println("Телевизор включен"); }
    public void off() { System.out.println("Телевизор выключен"); }
}
class LightOnCommand implements ICommand {
    Light light;
    public LightOnCommand(Light l){ light = l; }
    public void execute(){ light.on(); }
    public void undo(){ light.off(); }
}
class LightOffCommand implements ICommand {
    Light light;
    public LightOffCommand(Light l){ light = l; }
    public void execute(){ light.off(); }
    public void undo(){ light.on(); }
}
class TVOnCommand implements ICommand {
    TV tv;
    public TVOnCommand(TV t){ tv = t; }
    public void execute(){ tv.on(); }
    public void undo(){ tv.off(); }
}
class TVOffCommand implements ICommand {
    TV tv;
    public TVOffCommand(TV t){ tv = t; }
    public void execute(){ tv.off(); }
    public void undo(){ tv.on(); }
}

class ACOnCommand implements ICommand {
    AirConditioner ac;
    public ACOnCommand(AirConditioner a){ ac = a; }
    public void execute(){ ac.on(); }
    public void undo(){ ac.off(); }
}
class MacroCommand implements ICommand {
    List<ICommand> commands;
    public MacroCommand(List<ICommand> cmds){ commands = cmds; }

    public void execute(){
        for(ICommand c : commands) c.execute();
    }
    public void undo(){
        for(int i = commands.size()-1; i>=0; i--) commands.get(i).undo();
    }
}

class RemoteControl {
    Map<Integer, ICommand> slots = new HashMap<>();
    Stack<ICommand> history = new Stack<>();
    Stack<ICommand> redoStack = new Stack<>();

    public void setCommand(int slot, ICommand cmd){
        slots.put(slot, cmd);
    }
    public void pressButton(int slot){
        ICommand cmd = slots.get(slot);
        if(cmd == null){
            System.out.println("Команда не назначена!");
            return;
        }
        cmd.execute();
        history.push(cmd);
        redoStack.clear();
    }
    public void undo(){
        if(history.empty()) return;
        ICommand cmd = history.pop();
        cmd.undo();
        redoStack.push(cmd);
    }
    public void redo(){
        if(redoStack.empty()) return;
        ICommand cmd = redoStack.pop();
        cmd.execute();
        history.push(cmd);
    }
}
abstract class ReportGenerator {

    public final void generateReport(){
        fetchData();
        formatData();
        generateHeader();
        if(customerWantsSave()) saveReport();
        log("Отчет готов");
    }

    protected abstract void fetchData();
    protected abstract void formatData();
    protected abstract void generateHeader();

    protected void saveReport(){
        System.out.println("Сохранение отчета...");
    }
    protected boolean customerWantsSave(){
        return true;
    }
    protected void log(String msg){
        System.out.println("[LOG] " + msg);
    }
}

class PdfReport extends ReportGenerator {
    protected void fetchData(){ System.out.println("Получение данных для PDF"); }
    protected void formatData(){ System.out.println("Форматирование PDF"); }
    protected void generateHeader(){ System.out.println("Заголовок PDF"); }
}
class ExcelReport extends ReportGenerator {
    protected void fetchData(){ System.out.println("Получение данных Excel"); }
    protected void formatData(){ System.out.println("Формат Excel"); }
    protected void generateHeader(){ System.out.println("Заголовок Excel"); }

    protected boolean customerWantsSave(){
        return true;
    }
}
class HtmlReport extends ReportGenerator {
    protected void fetchData(){ System.out.println("Получение данных HTML"); }
    protected void formatData(){ System.out.println("Формат HTML"); }
    protected void generateHeader(){ System.out.println("Заголовок HTML"); }
}
interface IMediator {
    void sendMessage(String msg, User sender, String channel);
    void addUser(User user, String channel);
    void removeUser(User user, String channel);
}
class ChatMediator implements IMediator {

    Map<String, List<User>> channels = new HashMap<>();

    public void addUser(User user, String channel){
        channels.putIfAbsent(channel, new ArrayList<>());
        channels.get(channel).add(user);
        System.out.println(user.name + " подключился к каналу " + channel);
    }
    public void removeUser(User user, String channel){
        if(channels.containsKey(channel)){
            channels.get(channel).remove(user);
            System.out.println(user.name + " вышел из " + channel);
        }
    }
    public void sendMessage(String msg, User sender, String channel){
        if(!channels.containsKey(channel)){
            System.out.println("Канал не существует");
            return;
        }
        for(User u : channels.get(channel)){
            if(u != sender){
                u.receive(msg, sender.name, channel);
            }
        }
    }
}

class User {
    String name;
    IMediator mediator;

    public User(String name, IMediator m){
        this.name = name;
        mediator = m;
    }
    public void send(String msg, String channel){
        mediator.sendMessage(msg, this, channel);
    }
    public void receive(String msg, String from, String channel){
        System.out.println("[" + channel + "] " + from + " -> " + name + ": " + msg);
    }
}

public class Main {

    public static void main(String[] args) {

        System.out.println("===== УМНЫЙ ДОМ =====");
        Light light = new Light();
        TV tv = new TV();
        AirConditioner ac = new AirConditioner();

        RemoteControl remote = new RemoteControl();
        remote.setCommand(1, new LightOnCommand(light));
        remote.setCommand(2, new TVOnCommand(tv));
        remote.setCommand(3, new ACOnCommand(ac));

        List<ICommand> party = Arrays.asList(
                new LightOnCommand(light),
                new TVOnCommand(tv),
                new ACOnCommand(ac)
        );
        remote.setCommand(9, new MacroCommand(party));

        remote.pressButton(1);
        remote.pressButton(2);
        remote.undo();
        remote.redo();
        remote.pressButton(9);

        System.out.println("\n===== ОТЧЕТЫ =====");
        ReportGenerator pdf = new PdfReport();
        ReportGenerator excel = new ExcelReport();
        ReportGenerator html = new HtmlReport();

        pdf.generateReport();
        excel.generateReport();
        html.generateReport();

        System.out.println("\n===== ЧАТ =====");
        ChatMediator mediator = new ChatMediator();

        User u1 = new User("Alice", mediator);
        User u2 = new User("Bob", mediator);
        User u3 = new User("Charlie", mediator);

        mediator.addUser(u1, "general");
        mediator.addUser(u2, "general");
        mediator.addUser(u3, "games");

        u1.send("Привет всем!", "general");
        u2.send("Привет Alice!", "general");

        u3.send("Кто играет?", "games");
    }
}