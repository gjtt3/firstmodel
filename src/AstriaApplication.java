import Control.LoginFrame;
import Control.Theme;

public class AstriaApplication {
    public static void main(String[] args){

        //AstriaFrame frame=new AstriaFrame();
        Theme.install();
        LoginFrame frame = new LoginFrame();
    }
}