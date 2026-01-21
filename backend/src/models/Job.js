const mongoose = require('mongoose');

const jobSchema = new mongoose.Schema({
  title: {
    type: String,
    required: true,
    trim: true
  },
  company: {
    type: String,
    required: true,
    trim: true
  },
  location: {
    type: String,
    required: true,
    trim: true
  },
  description: {
    type: String,
    required: true
  },
  requirements: [{
    type: String,
    trim: true
  }],
  responsibilities: [{
    type: String,
    trim: true
  }],
  salary: {
    type: String,
    trim: true
  },
  employmentType: {
    type: String,
    enum: ['full-time', 'part-time', 'contract', 'internship'],
    default: 'full-time'
  },
  experienceLevel: {
    type: String,
    enum: ['entry', 'mid', 'senior', 'lead'],
    default: 'mid'
  },
  postedDate: {
    type: Date,
    default: Date.now
  },
  expiresDate: {
    type: Date
  },
  url: {
    type: String,
    required: true,
    unique: true
  },
  applyUrl: {
    type: String
  },
  skills: [{
    type: String,
    trim: true
  }],
  industry: {
    type: String,
    trim: true
  },
  remote: {
    type: Boolean,
    default: false
  },
  parsedSkills: [{
    type: String
  }],
  source: {
    type: String,
    required: true
  },
  applicationCount: {
    type: Number,
    default: 0
  },
  views: {
    type: Number,
    default: 0
  }
}, {
  timestamps: true
});

jobSchema.index({ title: 'text', description: 'text', company: 'text' });

module.exports = mongoose.model('Job', jobSchema);