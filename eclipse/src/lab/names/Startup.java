package lab.names;

import java.util.*;
import org.eclipse.core.resources.*;
import org.eclipse.core.runtime.*;
import org.eclipse.ui.IStartup;

public final class Startup implements IStartup {
    private static final Map<IProject,WorkspaceJob> pending=new HashMap<>();
    @Override public void earlyStartup(){
        IWorkspace ws=ResourcesPlugin.getWorkspace();
        ws.addResourceChangeListener(event->{
            Set<IProject> changed=new HashSet<>();
            try {
                event.getDelta().accept(d->{
                    IResource r=d.getResource();
                    if(r instanceof IProject p && (d.getFlags()&IResourceDelta.OPEN)!=0) changed.add(p);
                    if(r instanceof IFile f && (d.getKind()!=IResourceDelta.CHANGED ||
                        (d.getFlags()&(IResourceDelta.CONTENT|IResourceDelta.ENCODING|IResourceDelta.REPLACED))!=0)){
                        String n=f.getName();
                        if(n.endsWith(".java")||n.equals(".classpath")||n.equals(Checker.FILE)) changed.add(f.getProject());
                    }
                    return true;
                });
                for(IProject p:changed) if(p.isAccessible() && (p.getFile(Checker.FILE).exists() ||
                    event.getDelta().findMember(p.getFile(Checker.FILE).getFullPath())!=null)) schedule(p);
            } catch(CoreException e){Platform.getLog(Startup.class).log(e.getStatus());}
        },IResourceChangeEvent.POST_CHANGE);
        for(IProject p:ws.getRoot().getProjects()) if(p.isAccessible()&&p.getFile(Checker.FILE).exists()) schedule(p);
    }
    static synchronized void schedule(IProject p){
        WorkspaceJob old=pending.get(p);
        if(old!=null) old.cancel();
        WorkspaceJob job=new WorkspaceJob("Team Names — "+p.getName()){
            @Override public IStatus runInWorkspace(IProgressMonitor monitor){
                synchronized(Startup.class){pending.remove(p,this);}
                try {new Checker(p).run(false,monitor);return Status.OK_STATUS;}
                catch(OperationCanceledException e){return Status.CANCEL_STATUS;}
                catch(Exception e){return Status.error("Team Names: "+e.getMessage(),e);}
            }
        };
        pending.put(p,job);job.setRule(p);job.setSystem(true);job.schedule(600);
    }
}
