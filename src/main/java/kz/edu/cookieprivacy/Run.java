package kz.edu.cookieprivacy;

import java.io.File;
import java.nio.file.Files;
import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

/**
 * Tomcat-ты бөлек орнатпай іске қосу: mvn compile exec:java
 * Ашу: http://localhost:8080/cookie-privacy-demo/  (порт: -Dport=9090)
 */
public final class Run {
    private Run() {}

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getProperty("port", "8080"));
        String ctxPath = "/cookie-privacy-demo";

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(Files.createTempDirectory("cookie-demo-tomcat").toString());
        tomcat.setPort(port);
        tomcat.getConnector();

        File webapp = new File("src/main/webapp");
        Context ctx = tomcat.addWebapp(ctxPath, webapp.getAbsolutePath());

        // Servlet кластары (@WebServlet) target/classes ішінен оқылады
        WebResourceRoot resources = new StandardRoot(ctx);
        resources.addPreResources(new DirResourceSet(
                resources, "/WEB-INF/classes", new File("target/classes").getAbsolutePath(), "/"));
        ctx.setResources(resources);

        tomcat.start();
        System.out.println();
        System.out.println("Іске қосылды: http://localhost:" + port + ctxPath + "/");
        System.out.println("Тоқтату: Ctrl+C");
        tomcat.getServer().await();
    }
}
