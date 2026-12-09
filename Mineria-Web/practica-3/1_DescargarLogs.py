import urllib.request

# URLs oficiales del servidor FTP
url_julio = "ftp://ita.ee.lbl.gov/traces/NASA_access_log_Jul95.gz"
url_agosto = "ftp://ita.ee.lbl.gov/traces/NASA_access_log_Aug95.gz"

print("Descargando Archivos...")
urllib.request.urlretrieve(url_julio, "NASA_access_log_Jul95.gz")
print("Julio descargado")

urllib.request.urlretrieve(url_agosto, "NASA_access_log_Aug95.gz")
print("Agosto descargado")