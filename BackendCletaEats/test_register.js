const http = require('http');

const data = JSON.stringify({
  cedula: '1-2222-3333',
  nombre: 'Prueba Local',
  correoElectronico: 'prueba@test.com',
  contrasena: '123456',
  numeroCelular: '88889999',
  direccionExacta: ''
});

const options = {
  hostname: 'localhost',
  port: 3000,
  path: '/api/cliente/register',
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    'Content-Length': Buffer.byteLength(data)
  }
};

const req = http.request(options, (res) => {
  console.log(`STATUS: ${res.statusCode}`);
  res.on('data', (chunk) => {
    console.log(`BODY: ${chunk}`);
  });
});

req.on('error', (e) => {
  console.error(`problem with request: ${e.message}`);
});

req.write(data);
req.end();
