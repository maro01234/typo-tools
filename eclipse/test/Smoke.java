package lab.names;
import java.io.*;
import java.nio.charset.StandardCharsets;
import org.eclipse.core.resources.*;
import org.eclipse.core.runtime.*;
import org.eclipse.equinox.app.*;
import org.eclipse.jdt.core.*;

public class Smoke implements IApplication {
    static ByteArrayInputStream data(String s){return new ByteArrayInputStream(s.getBytes(StandardCharsets.UTF_8));}
    static String source="package example;\npublic class Order {\n public enum Status { OPEN, PAID }\n public void submitOrder() {}\n public void cancel(int id) {}\n public void cancel(String id) {}\n}\n";
    public Object start(IApplicationContext context)throws Exception{
        NullProgressMonitor m=new NullProgressMonitor();
        IProject p=ResourcesPlugin.getWorkspace().getRoot().getProject("IsolatedTest"+System.nanoTime());
        p.create(m);p.open(m);
        IProjectDescription d=p.getDescription();d.setNatureIds(new String[]{JavaCore.NATURE_ID});p.setDescription(d,m);
        IFolder src=p.getFolder("src");src.create(true,true,m);
        IJavaProject jp=JavaCore.create(p);
        jp.setRawClasspath(new IClasspathEntry[]{JavaCore.newSourceEntry(src.getFullPath())},p.getFolder("bin").getFullPath(),m);
        jp.setOption(JavaCore.COMPILER_SOURCE,"17");
        IFolder pkg=src.getFolder("example");pkg.create(true,true,m);
        IFile f=pkg.getFile("Order.java");f.create(data(source),true,m);
        IFile spec=p.getFile(Checker.FILE);
        new Checker(p).run(true,m);
        String original=new String(spec.getContents().readAllBytes(),StandardCharsets.UTF_8);
        System.out.println(original);
        if(!original.contains("method example.Order#cancel(int)")||!original.contains("method example.Order#cancel(String)"))throw new AssertionError();
        try{new Checker(p).run(true,m);throw new AssertionError();}catch(IOException ok){}
        f.setContents(data(source.replace("submitOrder","sendOrder").replace("PAID","PAID_OUT")),true,false,m);
        Checker c=new Checker(p);c.run(false,m);System.out.println(c.report());
        if(c.findings.size()!=4||f.findMarkers(Checker.MARK,true,0).length!=2||spec.findMarkers(Checker.MARK,true,0).length!=2)throw new AssertionError("rename");
        f.setContents(data(source),true,false,m);new Checker(p).run(false,m);
        if(p.findMarkers(Checker.MARK,true,2).length!=0)throw new AssertionError("clear");
        spec.setContents(data("bad rule\n"),true,false,m);new Checker(p).run(false,m);
        if(p.findMarkers(Checker.MARK,true,2).length!=1)throw new AssertionError("format");
        spec.delete(true,m);new Checker(p).run(false,m);
        if(p.findMarkers(Checker.MARK,true,2).length!=0)throw new AssertionError("delete");
        new Startup().earlyStartup();
        spec.create(data(original),false,m);
        f.setContents(data(source.replace("class Order","class Purchase").replace("enum Status","enum Stage")),true,false,m);
        await(p,14);
        String markers="";
        for(IMarker marker:f.findMarkers(Checker.MARK,true,0)) markers+=marker.getAttribute(IMarker.MESSAGE,"");
        if(!markers.contains("class example.Purchase")||!markers.contains("enum example.Purchase.Stage"))throw new AssertionError(markers);
        f.setContents(data(source),true,false,m);
        await(p,0);
        System.out.println("AUTO_CHECK_PASS");
        ResourcesPlugin.getWorkspace().save(true,m);
        System.out.println("TEAM_NAMES_TEST_PASS");
        return EXIT_OK;
    }
    static void await(IProject p,int expected)throws Exception{
        for(int i=0;i<100;i++){
            Thread.sleep(150);
            if(p.findMarkers(Checker.MARK,true,2).length==expected)return;
        }
        throw new AssertionError("Automatic markers "+p.findMarkers(Checker.MARK,true,2).length+" expected "+expected);
    }
    public void stop(){}
}
