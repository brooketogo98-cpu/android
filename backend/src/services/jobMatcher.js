async function matchJobsToResume(resume, limit = 10) {
  try {
    const Job = require('../models/Job');
    
    if (!resume || !resume.parsedSkills || resume.parsedSkills.length === 0) {
      return await Job.find().limit(limit);
    }

    const resumeSkills = resume.parsedSkills.map(skill => skill.toLowerCase());
    
    const allJobs = await Job.find();
    
    const scoredJobs = allJobs.map(job => {
      const jobSkills = job.parsedSkills || extractSkillsFromJob(job);
      const matchedSkills = jobSkills.filter(skill => 
        resumeSkills.includes(skill.toLowerCase())
      );

      const matchScore = calculateMatchScore(matchedSkills, jobSkills, resumeSkills);
      
      return {
        job,
        score: matchScore,
        matchedSkills
      };
    });

    scoredJobs.sort((a, b) => b.score - a.score);
    
    return scoredJobs.slice(0, limit).map(item => ({
      ...item.job.toObject(),
      matchScore: Math.round(item.score * 100),
      matchedSkills: item.matchedSkills
    }));
  } catch (error) {
    console.error('Job matching error:', error);
    const Job = require('../models/Job');
    return await Job.find().limit(limit);
  }
}

function extractSkillsFromJob(job) {
  const skills = [];
  const skillPatterns = [
    /\b(?:JavaScript|React|Angular|Vue|Node\.js|Python|Java|C#|C\+\+|PHP|Go|Ruby|SQL|MongoDB|PostgreSQL|AWS|Azure|Docker|Kubernetes)\b/gi
  ];

  const text = `${job.title} ${job.description} ${job.requirements.join(' ')}`;
  
  skillPatterns.forEach(pattern => {
    const matches = text.match(pattern);
    if (matches) {
      matches.forEach(skill => skills.push(skill.toLowerCase()));
    }
  });

  return Array.from(new Set(skills));
}

function calculateMatchScore(matchedSkills, jobSkills, resumeSkills) {
  const skillMatch = matchedSkills.length / Math.max(jobSkills.length, resumeSkills.length);
  const baseScore = skillMatch;

  return baseScore;
}

function rankJobsByRelevance(jobs, query) {
  return jobs.sort((a, b) => {
    if (a.matchScore > b.matchScore) return -1;
    if (a.matchScore < b.matchScore) return 1;
    
    if (a.title.toLowerCase().includes(query.toLowerCase()) && 
        !b.title.toLowerCase().includes(query.toLowerCase())) {
      return -1;
    }
    
    if (!a.title.toLowerCase().includes(query.toLowerCase()) && 
        b.title.toLowerCase().includes(query.toLowerCase())) {
      return 1;
    }
    
    return new Date(b.postedDate) - new Date(a.postedDate);
  });
}

module.exports = {
  matchJobsToResume,
  rankJobsByRelevance
};