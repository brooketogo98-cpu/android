const fs = require('fs');
const path = require('path');
const pdfParse = require('pdf-parse');

async function parseResume(filePath) {
  try {
    const fileExt = path.extname(filePath).toLowerCase();
    
    let textContent = '';
    
    if (fileExt === '.pdf') {
      const dataBuffer = fs.readFileSync(filePath);
      const data = await pdfParse(dataBuffer);
      textContent = data.text;
    } else if (fileExt === '.txt') {
      textContent = fs.readFileSync(filePath, 'utf8');
    } else if (fileExt === '.doc' || fileExt === '.docx') {
      textContent = await parseWordDocument(filePath);
    } else {
      throw new Error('Unsupported file type');
    }

    return extractInformation(textContent);
  } catch (error) {
    console.error('Resume parsing error:', error);
    throw new Error('Failed to parse resume');
  }
}

async function parseWordDocument(filePath) {
  return 'Placeholder for Word document parsing';
}

function extractInformation(text) {
  const parsedData = {
    personalInfo: extractPersonalInfo(text),
    education: extractEducation(text),
    experience: extractExperience(text),
    skills: extractSkills(text),
    certifications: extractCertifications(text),
    summary: extractSummary(text)
  };

  return parsedData;
}

function extractPersonalInfo(text) {
  const namePattern = /([A-Z][a-z]+)(?:\s+[A-Z][a-z]+)*/;
  const emailPattern = /[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}/;
  const phonePattern = /(\+?\d{1,3}[-.\s]?)?(\(?\d{3}\)?[-.\s]?)?\d{3}[-.\s]?\d{4}/;
  const linkedinPattern = /linkedin\.com\/in\/[a-zA-Z0-9_-]+/;
  const githubPattern = /github\.com\/[a-zA-Z0-9_-]+/;

  return {
    name: extractPattern(text, namePattern),
    email: extractPattern(text, emailPattern),
    phone: extractPattern(text, phonePattern),
    linkedin: extractPattern(text, linkedinPattern),
    github: extractPattern(text, githubPattern)
  };
}

function extractEducation(text) {
  const education = [];
  const educationPattern = /(Bachelor|Master|PhD|Associate|Degree|Diploma).*?(?:\n|$)/g;
  
  let match;
  while ((match = educationPattern.exec(text)) !== null) {
    education.push({
      degree: match[1],
      school: '',
      year: '',
      gpa: ''
    });
  }

  return education;
}

function extractExperience(text) {
  const experience = [];
  const experiencePattern = /(\w+\s+\w+)\s*-\s*(\w+\s+\w+)?\n(.*?)(?=\n|$)/g;
  
  let match;
  while ((match = experiencePattern.exec(text)) !== null) {
    experience.push({
      title: match[1],
      company: '',
      startDate: '',
      endDate: '',
      description: match[3]
    });
  }

  return experience;
}

function extractSkills(text) {
  const skillsPattern = /(?:Skills|Technical Skills|Key Skills):?\s*([\s\S]*?)(?=\n\n|$)/i;
  const skillsMatch = text.match(skillsPattern);
  
  if (skillsMatch) {
    const skillsText = skillsMatch[1];
    const skillsList = skillsText.split(/[,;\n]/).map(skill => skill.trim()).filter(skill => skill);
    
    return skillsList.map(skill => ({
      name: skill,
      level: 'intermediate'
    }));
  }

  return [];
}

function extractCertifications(text) {
  const certifications = [];
  const certPattern = /(?:Certification|Certified).*?(?:\n|$)/g;
  
  let match;
  while ((match = certPattern.exec(text)) !== null) {
    certifications.push({
      name: match[0].trim(),
      issuer: '',
      date: ''
    });
  }

  return certifications;
}

function extractSummary(text) {
  const summaryPattern = /(?:Summary|Professional Summary|Objective):?\s*([\s\S]*?)(?=\n\n|$)/i;
  const summaryMatch = text.match(summaryPattern);
  
  return summaryMatch ? summaryMatch[1].trim() : '';
}

function extractPattern(text, pattern) {
  const match = text.match(pattern);
  return match ? match[0].trim() : '';
}

module.exports = {
  parseResume
};