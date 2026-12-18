package lab.names;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;
import org.eclipse.core.resources.*;
import org.eclipse.core.runtime.*;
import org.eclipse.jdt.core.*;

final class Checker {
    static final String FILE = "team-names.txt", MARK = "lab.names.issue";
    static final String HEADER = "# Team Names v1\n# UTF-8. One approved declaration per line. Review changes in Git.\n";
    static final Pattern RULE = Pattern.compile(
        "(?:(?:class|enum|interface|record|annotation) [^\\s#()]+|constant [^\\s#()]+#[^\\s#()]+|method [^\\s#()]+#[^\\s#()]+\\([^()]*\\))");
    record Site(IFile file, int line, int start, int end) {}
    record Finding(String kind, String name, Site site) {}
    private final IProject project;
    private final IFile spec;
    private final Map<String,List<Site>> actual = new TreeMap<>();
    private final Map<String,Site> expected = new LinkedHashMap<>();
    final List<Finding> findings = new ArrayList<>();
    Checker(IProject p) { project=p; spec=p.getFile(FILE); }

    void run(boolean create, IProgressMonitor monitor) throws CoreException, IOException {
        if (!project.isAccessible()) return;
        if (!create && !spec.exists()) { clear(); return; }
        if (create && spec.exists()) throw new IOException(FILE+" が既にあります。上書きしません。");
        IJavaProject java = JavaCore.create(project);
        if (!project.hasNature(JavaCore.NATURE_ID)) throw new IOException("Java プロジェクトを選択してください。");
        for (IPackageFragment pkg : java.getPackageFragments()) {
            if (monitor.isCanceled()) throw new OperationCanceledException();
            if (pkg.getKind()!=IPackageFragmentRoot.K_SOURCE || !java.equals(pkg.getJavaProject())) continue;
            for (ICompilationUnit unit : pkg.getCompilationUnits()) {
                if (!(unit.getResource() instanceof IFile f) || !project.equals(f.getProject()) || f.isDerived(IResource.CHECK_ANCESTORS)) continue;
                Source source = new Source(f, unit.getSource());
                for (IType type : unit.getTypes()) collect(type,source);
            }
        }
        if (create) {
            if (actual.isEmpty()) throw new IOException("Java の宣言が見つかりません。ソースフォルダーを確認してください。");
            String data = HEADER + String.join("\n",actual.keySet()) + "\n";
            spec.create(new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8)),false,monitor);
            spec.setCharset("UTF-8",monitor);
        }
        String text;
        try (InputStream input=spec.getContents()) {
            text=new String(input.readAllBytes(),StandardCharsets.UTF_8);
        }
        Source rules=new Source(spec,text);
        int offset=0;
        for(String line:text.split("(?<=\\n)",-1)) {
            String key=line.replaceFirst("^\uFEFF","").strip();
            if(!key.isEmpty() && !key.startsWith("#")) {
                Site at=rules.site(offset+line.indexOf(key),key.length());
                if(!RULE.matcher(key).matches() || key.indexOf('\uFFFD')>=0)
                    findings.add(new Finding("仕様書の書式エラー",key,at));
                else if(expected.putIfAbsent(key,at)!=null)
                    findings.add(new Finding("仕様書の重複",key,at));
            }
            offset+=line.length();
        }
        if(findings.isEmpty()) {
            actual.forEach((key,sites)->{
                if(!expected.containsKey(key)) for(Site site:sites) findings.add(new Finding("仕様外",key,site));
            });
            expected.forEach((key,site)->{
                if(!actual.containsKey(key)) findings.add(new Finding("未検出",key,site));
            });
        }
        if(monitor.isCanceled()) throw new OperationCanceledException();
        clear();
        for(Finding finding:findings) {
            Site at=finding.site;
            at.file.createMarker(MARK,Map.of(IMarker.MESSAGE,"[Team Names] "+finding.kind+"  "+finding.name,
                IMarker.SEVERITY,IMarker.SEVERITY_WARNING,IMarker.LINE_NUMBER,at.line,
                IMarker.CHAR_START,at.start,IMarker.CHAR_END,at.end,IMarker.SOURCE_ID,"lab.names"));
        }
    }
    private void clear() throws CoreException { project.deleteMarkers(MARK,true,IResource.DEPTH_INFINITE); }
    private void add(String key,IMember member,Source source) throws JavaModelException {
        ISourceRange r=member.getNameRange();
        if(r!=null && r.getOffset()>=0)
            actual.computeIfAbsent(key,k->new ArrayList<>()).add(source.site(r.getOffset(),r.getLength()));
    }
    private void collect(IType t, Source source) throws JavaModelException {
        String name=t.getFullyQualifiedName('.');
        String kind=t.isAnnotation()?"annotation":t.isEnum()?"enum":t.isRecord()?"record":t.isInterface()?"interface":"class";
        add(kind+" "+name,t,source);
        if(t.isEnum()) for(IField f:t.getFields()) if(f.isEnumConstant())
            add("constant "+name+"#"+f.getElementName(),f,source);
        for(IMethod m:t.getMethods()) if(!m.isConstructor()) {
            StringJoiner args=new StringJoiner(",","(",")");
            for(String param:m.getParameterTypes()) args.add(Signature.toString(param).replaceAll("\\s+",""));
            add("method "+name+"#"+m.getElementName()+args,m,source);
        }
        for(IType inner:t.getTypes()) collect(inner,source);
    }
    String report(){
        StringBuilder b=new StringBuilder("判定\t宣言\tファイル\t行\n");
        for(Finding f:findings) b.append(f.kind).append('\t').append(f.name.replace('\t',' ')).append('\t')
            .append(f.site.file.getProjectRelativePath()).append('\t').append(f.site.line).append('\n');
        return b.toString();
    }
    static class Source {
        final IFile file;
        final int[] starts;
        Source(IFile file,String text){
            this.file=file;
            starts=java.util.stream.IntStream.range(0,text.length()).filter(i->text.charAt(i)=='\n').toArray();
        }
        Site site(int at,int length){
            int pos=Arrays.binarySearch(starts,at);
            return new Site(file,pos<0?-pos:pos+1,at,at+length);
        }
    }
}
