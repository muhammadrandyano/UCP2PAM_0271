const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const Hewan = sequelize.define('Hewan', {
  id: {
    type: DataTypes.INTEGER,
    autoIncrement: true,
    primaryKey: true
  },
  nama: {
    type: DataTypes.STRING,
    allowNull: false
  },
  jenis: {
    type: DataTypes.STRING,
    allowNull: false
  },
  umur: {
    type: DataTypes.INTEGER,
    allowNull: true
  },
  tanggal_lahir: {
    type: DataTypes.DATEONLY, 
    allowNull: true 
  },
  harga: {
    type: DataTypes.INTEGER,
    allowNull: true,
    defaultValue: 0
  },
  status: {
    type: DataTypes.STRING,
    allowNull: true,
    defaultValue: 'tersedia'
  }
});

module.exports = Hewan;
