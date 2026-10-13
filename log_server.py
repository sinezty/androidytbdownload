import http.server
import socketserver
import sys
import datetime

PORT = 8888

class LogHandler(http.server.BaseHTTPRequestHandler):
    def do_POST(self):
        content_length = int(self.headers.get('Content-Length', 0))
        post_data = self.rfile.read(content_length).decode('utf-8', errors='replace')
        
        timestamp = datetime.datetime.now().strftime("%H:%M:%S")
        client_ip = self.client_address[0]
        
        log_line = f"[{timestamp}] [{client_ip}] {post_data}"
        print(log_line, flush=True)
        
        with open("live_logs.txt", "a", encoding="utf-8") as f:
            f.write(log_line + "\n")
            
        self.send_response(200)
        self.send_header('Content-Type', 'text/plain')
        self.end_headers()
        self.wfile.write(b"OK")
        
    def log_message(self, format, *args):
        # Suppress default HTTP request logging so only log lines appear
        pass

if __name__ == "__main__":
    print(f"🚀 Live Log Server listening on 0.0.0.0:{PORT}...", flush=True)
    with socketserver.TCPServer(("0.0.0.0", PORT), LogHandler) as httpd:
        try:
            httpd.serve_forever()
        except KeyboardInterrupt:
            print("\nShutting down log server.")
