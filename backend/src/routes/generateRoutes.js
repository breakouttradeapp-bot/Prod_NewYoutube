const express = require('express');
const router = express.Router();
const generateController = require('../controllers/generateController');
const validateInput = require('../middleware/validateInput');

// POST /api/generate
router.post('/generate', validateInput, generateController.generate);

module.exports = router;
