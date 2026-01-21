const mongoose = require('mongoose');

const resumeSchema = new mongoose.Schema({
  userId: {
    type: mongoose.Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },
  fileName: {
    type: String,
    required: true
  },
  fileSize: {
    type: Number,
    required: true
  },
  fileType: {
    type: String,
    required: true
  },
  fileUrl: {
    type: String,
    required: true
  },
  parsedData: {
    personalInfo: {
      name: String,
      email: String,
      phone: String,
      address: String,
      linkedin: String,
      github: String
    },
    education: [{
      degree: String,
      school: String,
      year: String,
      gpa: String
    }],
    experience: [{
      title: String,
      company: String,
      startDate: String,
      endDate: String,
      description: String
    }],
    skills: [{
      name: String,
      level: String
    }],
    certifications: [{
      name: String,
      issuer: String,
      date: String
    }],
    summary: String
  },
  parsedSkills: [{
    type: String
  }],
  isActive: {
    type: Boolean,
    default: false
  },
  uploadDate: {
    type: Date,
    default: Date.now
  }
});

module.exports = mongoose.model('Resume', resumeSchema);