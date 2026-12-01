const { Combo, Restaurante } = require('../models');

//  Precios fijos
const preciosCombos = {
    1: 4000,
    2: 5000,
    3: 6000,
    4: 7000,
    5: 8000,
    6: 9000,
    7: 10000,
    8: 11000,
    9: 12000
};

// Crear un nuevo combo
exports.createCombo = async (req, res) => {
    try {
        const { numeroCombo, descripcion, urlImagen, idRestaurante } = req.body;

        if (!numeroCombo || !descripcion || !idRestaurante) {
            return res.status(400).json({ error: 'Faltan campos obligatorios.' });
        }

        // 🔥 Validar rango
        if (numeroCombo < 1 || numeroCombo > 9) {
            return res.status(400).json({ error: 'El número de combo debe estar entre 1 y 9.' });
        }

        const precio = preciosCombos[numeroCombo];

        const restaurante = await Restaurante.findByPk(idRestaurante);
        if (!restaurante) {
            return res.status(404).json({ error: 'El restaurante no existe.' });
        }

        const existingCombo = await Combo.findOne({ where: { idRestaurante, numeroCombo } });
        if (existingCombo) {
            return res.status(400).json({ error: 'Ya existe ese combo en este restaurante.' });
        }

        const nuevoCombo = await Combo.create({
            numeroCombo,
            descripcion,
            precio,
            urlImagen,
            idRestaurante
        });

        res.status(201).json(nuevoCombo);
    } catch (error) {
        res.status(500).json({ error: 'Error al crear combo' });
    }
};

// Obtener combos por restaurante
exports.getCombosByRestaurante = async (req, res) => {
    try {
        const { idRestaurante } = req.params;

        const combos = await Combo.findAll({
            where: { idRestaurante }
        });

        res.json(combos);
    } catch (error) {
        res.status(500).json({ error: 'Error al obtener combos' });
    }
};

// Obtener combo por ID
exports.getComboById = async (req, res) => {
    try {
        const combo = await Combo.findByPk(req.params.id);

        if (!combo) return res.status(404).json({ error: 'No encontrado' });

        res.json(combo);
    } catch {
        res.status(500).json({ error: 'Error interno' });
    }
};

// Actualizar combo
exports.updateCombo = async (req, res) => {
    try {
        const { id } = req.params;
        const { numeroCombo, descripcion, urlImagen, idRestaurante } = req.body;

        if (!numeroCombo || !descripcion || !idRestaurante) {
            return res.status(400).json({ error: 'Campos obligatorios faltantes' });
        }

        if (numeroCombo < 1 || numeroCombo > 9) {
            return res.status(400).json({ error: 'Número inválido (1-9)' });
        }

        const combo = await Combo.findByPk(id);
        if (!combo) return res.status(404).json({ error: 'No encontrado' });

        const precio = preciosCombos[numeroCombo];

        const existingCombo = await Combo.findOne({
            where: { idRestaurante, numeroCombo }
        });

        if (existingCombo && existingCombo.id !== combo.id) {
            return res.status(400).json({ error: 'Ya existe ese combo' });
        }

        await combo.update({
            numeroCombo,
            descripcion,
            precio,
            urlImagen,
            idRestaurante
        });

        res.json(combo);
    } catch {
        res.status(500).json({ error: 'Error al actualizar' });
    }
};

// Eliminar combo
exports.deleteCombo = async (req, res) => {
    try {
        const combo = await Combo.findByPk(req.params.id);
        if (!combo) return res.status(404).json({ error: 'No encontrado' });

        await combo.destroy();

        res.json({ mensaje: 'Eliminado' });
    } catch {
        res.status(500).json({ error: 'Error al eliminar' });
    }
};