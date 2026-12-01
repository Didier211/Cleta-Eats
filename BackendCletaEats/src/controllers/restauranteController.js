const { Restaurante } = require('../models');

// Crear restaurante
exports.createRestaurante = async (req, res) => {
    try {
        const count = await Restaurante.count();
        if (count >= 7) {
            return res.status(400).json({ error: 'Máximo 7 restaurantes' });
        }

        const { nombre, cedulaJuridica, direccion, tipoComida, latitud, longitud } = req.body;

        if (!nombre || !cedulaJuridica || !direccion || !tipoComida) {
            return res.status(400).json({ error: 'Campos obligatorios faltantes' });
        }

        const existing = await Restaurante.findOne({ where: { cedulaJuridica } });
        if (existing) {
            return res.status(400).json({ error: 'Cédula ya existe' });
        }

        const nuevo = await Restaurante.create({
            nombre,
            cedulaJuridica,
            direccion,
            tipoComida,
            latitud: latitud || null,
            longitud: longitud || null
        });

        res.status(201).json(nuevo);
    } catch {
        res.status(500).json({ error: 'Error al crear' });
    }
};

// Obtener todos
exports.getAllRestaurantes = async (req, res) => {
    const data = await Restaurante.findAll();
    res.json(data);
};

// Obtener uno
exports.getRestauranteById = async (req, res) => {
    const r = await Restaurante.findByPk(req.params.id);
    if (!r) return res.status(404).json({ error: 'No encontrado' });

    res.json(r);
};

// Actualizar
exports.updateRestaurante = async (req, res) => {
    try {
        const { id } = req.params;
        const { nombre, cedulaJuridica, direccion, tipoComida, latitud, longitud } = req.body;

        const restaurante = await Restaurante.findByPk(id);
        if (!restaurante) return res.status(404).json({ error: 'No encontrado' });

        // Validar duplicado
        const existing = await Restaurante.findOne({ where: { cedulaJuridica } });
        if (existing && existing.id !== parseInt(id)) {
            return res.status(400).json({ error: 'Cédula duplicada' });
        }

        await restaurante.update({
            nombre,
            cedulaJuridica,
            direccion,
            tipoComida,
            latitud: latitud !== undefined ? latitud : restaurante.latitud,
            longitud: longitud !== undefined ? longitud : restaurante.longitud
        });

        res.json(restaurante);
    } catch {
        res.status(500).json({ error: 'Error al actualizar' });
    }
};

// Eliminar
exports.deleteRestaurante = async (req, res) => {
    try {
        const restaurante = await Restaurante.findByPk(req.params.id);
        if (!restaurante) return res.status(404).json({ error: 'No encontrado' });

        await restaurante.destroy();

        res.json({ mensaje: 'Eliminado' });
    } catch {
        res.status(500).json({ error: 'Error al eliminar' });
    }
};