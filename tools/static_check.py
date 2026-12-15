from pathlib import Path
import re, xml.etree.ElementTree as E, sys
p=Path.cwd(); j=p/'src/main/java/com/wqms'; v=p/'src/main/webapp/WEB-INF/jsp'
c=(j/'controller/PortalController.java').read_text(); mappings={m:set(re.findall(r'"(/[^" ]*)"',arg)) for m,arg in []}; get=set(); post=set()
for kind,arg in re.findall(r'@(Get|Post)Mapping\((.*?)\)',c):
 (get if kind=='Get' else post).update(re.findall(r'"(/[^" ]*)"',arg))
forms=0; errors=[]; links=0; includes=0
for f in v.rglob('*.jsp'):
 s=f.read_text()
 if not s.strip():errors.append(f'empty JSP: {f}')
 for match in re.finditer(r'<form\b[^>]*>.*?</form>',s,re.S|re.I):
  forms+=1; form=match.group(); action=re.search(r'action="\$\{pageContext.request.contextPath\}([^"?]+)"',form)
  if not action or action.group(1) not in post:errors.append(f'Unmapped form: {f.name}: {action.group(1) if action else form[:100]}')
  if 'name="_csrf"' not in form:errors.append(f'No token: {f.name}')
 for path in re.findall(r'(?:href|src)="\$\{pageContext.request.contextPath\}(/[^"?<]*)',s):
  if '${' in path:continue
  if path.startswith('/css/'):
   if not (p/'src/main/resources/static'/path.lstrip('/')).is_file():errors.append(f'CSS missing: {path}')
  elif path not in get:errors.append(f'Unmapped link: {f.name}: {path}')
  links+=1
 for inc in re.findall(r'<%@ include file="([^"]+)"',s):
  includes+=1
  if not (f.parent/inc).is_file():errors.append(f'Include missing: {inc}')
 if s.count('<%')!=s.count('%>'):errors.append(f'JSP delimiters: {f.name}')
 for expr in re.findall(r'<%=(.*?)%>',s,re.S):
  if 'HtmlUtils.htmlEscape' not in expr:errors.append(f'Unescaped expression: {f.name}')
for f in [j/'controller/PortalController.java',j/'controller/PortalErrorController.java',j/'exception/GlobalExceptionHandler.java']:
 for view in re.findall(r'(?:return\s+|\?\s*|:\s*)"([a-z][a-z-]+)"\s*;',f.read_text()):
  if view not in ['user','admin'] and not (v/(view+'.jsp')).is_file():errors.append(f'View missing: {view}')
for f in [p/'pom.xml']:
 E.parse(f)
props=(p/'src/main/resources/application.properties').read_text()
assert 'spring.datasource.password=${DB_PASSWORD:}' in props
assert 'ddl-auto=validate' in props
assert 'wqms_v4_demo' in props
assert 'server.address=127.0.0.1' in props
assert 'spring-security-crypto' not in (p/'pom.xml').read_text()
assert 'create-drop' not in props
assert 'server.error.whitelabel.enabled=false' in props
assert (j/'controller/PortalErrorController.java').is_file()
assert 'implements ErrorController' in (j/'controller/PortalErrorController.java').read_text()
assert 'pbkdf2-sha256$600000$' in (p/'database/schema.sql').read_text()
assert not (p/'src/main/webapp/uploads').exists()
assert not (j/'config/StaticResourceConfig.java').exists()
assert not any(not f.stat().st_size for f in p.rglob('*') if f.is_file() and 'target' not in f.parts)
# source-only known legacy credentials should be absent
for f in p.rglob('*'):
 if 'target' not in f.parts and f.is_file() and f.suffix in ['.java','.jsp','.properties','.md','.sql','.ps1']:
  s=f.read_text();
  if 'admin123' in s or 'admin@water.com' in s:errors.append(f'Obsolete demo credential: {f}')
print(f'POM XML parse: OK; GET mapping aliases: {len(get)}; POST mappings: {len(post)}')
print(f'Static checks: {forms} form definitions, {links} context-relative static links, {includes} include references, {len(list(v.rglob("*.jsp")))} JSP files')
print("Test methods authored:",sum(len(re.findall(r"@Test\b",f.read_text())) for f in (p/"src/test").rglob("*.java")))
print('Static errors:',len(errors)); print('\n'.join(errors)); sys.exit(bool(errors))
