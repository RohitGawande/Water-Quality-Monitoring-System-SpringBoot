"""Read-only HTTP smoke test. Requires running V4 and the default demo accounts."""
import argparse
from http.cookiejar import CookieJar
from html.parser import HTMLParser
from urllib.request import build_opener, HTTPCookieProcessor, Request
from urllib.parse import urlencode, urlsplit
from urllib.error import HTTPError

class TokenParser(HTMLParser):
    token = None
    def handle_starttag(self, tag, attrs):
        attributes = dict(attrs)
        if tag == 'input' and attributes.get('name') == '_csrf':
            self.token = attributes.get('value')

parser = argparse.ArgumentParser()
parser.add_argument('--base', default='http://127.0.0.1:8080')
base = parser.parse_args().base.rstrip('/')
if urlsplit(base).hostname not in ('localhost', '127.0.0.1'):
    parser.error('Use a local V4 server.')

def check(condition, description):
    if not condition:
        raise AssertionError(description)
    print('PASS:', description)

def request(client, path, form=None):
    data = urlencode(form).encode() if form is not None else None
    try:
        with client.open(Request(base + path, data=data), timeout=15) as res:
            return res.status, res.geturl(), res.read().decode('utf-8', 'replace')
    except HTTPError as res:
        return res.code, res.geturl(), res.read().decode('utf-8', 'replace')

def token(html):
    p = TokenParser(); p.feed(html)
    check(bool(p.token), 'Rendered CSRF token')
    return p.token

public = build_opener(HTTPCookieProcessor(CookieJar()))
status, _, body = request(public, '/')
check(status == 200 and 'Water Quality Monitoring System · V4' in body, 'V4 homepage JSP rendered')
check(request(public, '/css/portal.css')[0] == 200, 'Local CSS served')
status, url, _ = request(public, '/user-login.jsp')
check(status == 200 and url.endswith('/user-login'), 'Legacy JSP URL redirects')
status, _, body = request(public, '/nonexistent-v4-smoke-route')
check(status == 404 and 'Request could not be completed' in body, 'Custom 404 page rendered')
check(request(public, '/admin-dashboard')[1].endswith('/admin-login'), 'Anonymous admin access blocked')
for role, email, password, pages in [
    ('user', 'user@wqms.example', 'Citizen@123', ['/user-dashboard','/my-complaints','/report-issue','/profile']),
    ('admin', 'admin@wqms.example', 'Admin@123', ['/admin-dashboard','/manage-complaints','/manage-users'])]:
    client = build_opener(HTTPCookieProcessor(CookieJar()))
    path = '/' + role + '-login'
    status, _, html = request(client, path)
    check(status == 200, role + ' login JSP')
    csrf = token(html)
    status, _, html = request(client, path, {'email':email,'password':'Incorrect@123','_csrf':csrf})
    check(status == 200 and 'Invalid' in html, role + ' wrong password rejected')
    status, url, html = request(client, path, {'email':email,'password':password,'_csrf':token(html)})
    check(status == 200 and url.endswith('/'+role+'-dashboard'), role + ' demo login and dashboard')
    for page in pages:
        status, url, html = request(client, page)
        check(status == 200 and url.endswith(page) and 'Water Quality Monitoring System · V4' in html, role+' '+page)
    if role == 'user':
        check(request(client, '/admin-dashboard')[1].endswith('/admin-login'), 'Citizen cannot open admin dashboard')
    status, _, html = request(client, '/'+role+'-dashboard')
    status, url, _ = request(client, '/'+role+'-logout', {'_csrf':token(html)})
    check(status == 200 and url.endswith(path), role + ' logout')
    check(request(client, '/'+role+'-dashboard')[1].endswith(path), role + ' protected route after logout')
print('HTTP smoke checks passed. No complaint or account data was modified.')
