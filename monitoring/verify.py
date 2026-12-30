"""Generate read-only traffic and check the actual provisioned panel queries."""
import json
import math
import time
from urllib.request import urlopen
from urllib.parse import urlencode
from urllib.error import URLError

def read(url):
    with urlopen(url, timeout=4) as response:
        return response.read().decode()

def query(expression):
    url = 'http://prometheus:9090/api/v1/query?' + urlencode({'query':expression})
    return [float(x['value'][1]) for x in json.loads(read(url))['data']['result']]

def require(ok, reason):
    if not ok:
        raise ValueError(reason)

def main():
    deadline = time.monotonic() + 150
    last = ''
    while time.monotonic() < deadline:
        try:
            for _ in range(5):
                read('http://app:8080/api/students')
            metrics = read('http://app:8080/actuator/prometheus')
            require('http_server_requests_seconds_bucket' in metrics, 'Waiting for HTTP histogram')
            require(query('up{job="student-api"}') == [1], 'Waiting for scrape target')
            grafana = 'http://grafana:3000/api/'
            ds = json.loads(read(grafana+'datasources/uid/student-prom'))
            require(ds['url'].rstrip('/') == 'http://prometheus:9090', 'Wrong data source URL')
            dashboard = json.loads(read(grafana+'dashboards/uid/student-latency'))['dashboard']
            require(len(dashboard['panels']) == 4, 'Dashboard panels missing')
            results = {}
            for panel in dashboard['panels']:
                numbers = query(panel['targets'][0]['expr'])
                require(any(math.isfinite(n) and n > 0 for n in numbers),
                        'Waiting for samples: ' + panel['title'])
                results[panel['title']] = numbers
            print('PASS: target UP, Grafana provisioned, all four Prometheus queries returned data.')
            print(results)
            return
        except (URLError, OSError, ValueError, KeyError, IndexError) as exc:
            last = str(exc)
            print(last)
            time.sleep(2)
    raise SystemExit('FAIL: ' + last)

if __name__ == '__main__':
    main()
