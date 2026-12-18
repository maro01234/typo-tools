package lab.names;

import java.nio.file.Files;
import org.eclipse.core.commands.*;
import org.eclipse.core.resources.*;
import org.eclipse.core.runtime.*;
import org.eclipse.jdt.core.IJavaElement;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.*;
import org.eclipse.ui.*;
import org.eclipse.ui.handlers.HandlerUtil;

public final class Command extends AbstractHandler {
    public Object execute(ExecutionEvent event) throws ExecutionException {
        Shell shell=HandlerUtil.getActiveShell(event);
        Display display=shell.getDisplay();
        IWorkbenchPage page=HandlerUtil.getActiveWorkbenchWindowChecked(event).getActivePage();
        IProject p=null;
        if(HandlerUtil.getCurrentSelection(event) instanceof IStructuredSelection s) {
            Object item=s.getFirstElement();
            if(item instanceof IJavaElement j && j.getJavaProject()!=null) p=j.getJavaProject().getProject();
            else if(item instanceof IResource r)p=r.getProject();
            else if(item instanceof IAdaptable a && a.getAdapter(IResource.class)!=null) p=a.getAdapter(IResource.class).getProject();
        } else if(page.getActiveEditor()!=null){
            IFile f=page.getActiveEditor().getEditorInput().getAdapter(IFile.class);
            if(f!=null)p=f.getProject();
        }
        if(p==null||!p.isAccessible()){
            MessageDialog.openInformation(shell,"Team Names","Package Explorer で Java プロジェクトを選択してください。");return null;
        }
        IProject project=p;
        String id=event.getCommand().getId();
        boolean create=id.equals("lab.names.create"),export=id.equals("lab.names.export");
        if(!create&&!project.getFile(Checker.FILE).exists()){
            MessageDialog.openInformation(shell,"Team Names",project.getName()+" 直下に team-names.txt がありません。");return null;
        }
        if(create&&!MessageDialog.openConfirm(shell,"Team Names",project.getName()+" の保存済み宣言を仕様書にします。既存の仕様書は上書きしません。続行しますか？"))return null;
        String dest=null;
        if(export){
            FileDialog dialog=new FileDialog(shell,SWT.SAVE);
            dialog.setFileName("team-names-report.tsv");dialog.setOverwrite(true);
            dest=dialog.open();if(dest==null)return null;
            if(!dest.toLowerCase(java.util.Locale.ROOT).endsWith(".tsv")){
                MessageDialog.openError(shell,"Team Names","拡張子 .tsv を指定してください。");return null;
            }
        }
        String output=dest;
        WorkspaceJob job=new WorkspaceJob("Team Names — "+p.getName()){
            public IStatus runInWorkspace(IProgressMonitor monitor){
                try{
                    Checker c=new Checker(project);
                    c.run(create,monitor);
                    if(export) Files.writeString(java.nio.file.Path.of(output),"\uFEFF"+c.report());
                    display.asyncExec(()->{
                        if(shell.isDisposed())return;
                        try{if(!c.findings.isEmpty())page.showView("org.eclipse.ui.views.ProblemView");}
                        catch(PartInitException e){Platform.getLog(Command.class).log(e.getStatus());}
                        MessageDialog.openInformation(shell,"Team Names",project.getName()+"\n"+(create?"team-names.txt を作成しました。\n":"")
                            +"指摘 "+c.findings.size()+" 件"+(export?"\n"+output:""));
                    });
                } catch(OperationCanceledException e){return Status.CANCEL_STATUS;}
                catch(Exception e){display.asyncExec(()->{if(!shell.isDisposed())MessageDialog.openError(shell,"Team Names",e.toString());});}
                return Status.OK_STATUS;
            }
        };
        job.setRule(project);job.schedule();return null;
    }
}
