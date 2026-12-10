const { body } = require('express-validator');

exports.createHewan = [
  body('nama').trim().escape().notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis').trim().escape().notEmpty().withMessage('Jenis hewan wajib diisi'),
];
