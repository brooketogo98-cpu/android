const express = require('express');
const Job = require('../models/Job');
const User = require('../models/User');
const { authenticateToken } = require('../middleware/auth');
const { matchJobsToResume } = require('../services/jobMatcher');
const { scrapeJobSites } = require('../services/jobScraper');

const router = express.Router();

router.get('/search', authenticateToken, async (req, res) => {
  try {
    const { keyword, location, limit = 10 } = req.query;
    
    const user = await User.findById(req.userId).populate('uploadedResumes');
    
    let jobs;
    
    if (user.skills && user.skills.length > 0) {
      const activeResume = user.uploadedResumes.find(resume => resume.isActive);
      jobs = await matchJobsToResume(activeResume || user.uploadedResumes[0], limit);
    } else {
      jobs = await Job.find({ 
        $or: [
          { title: { $regex: keyword, $options: 'i' } },
          { description: { $regex: keyword, $options: 'i' } }
        ],
        location: { $regex: location, $options: 'i' }
      }).limit(limit);
    }

    res.json(jobs);
  } catch (error) {
    console.error('Job search error:', error);
    res.status(500).json({ message: 'Server error during job search' });
  }
});

router.get('/', authenticateToken, async (req, res) => {
  try {
    const jobs = await Job.find();
    res.json(jobs);
  } catch (error) {
    console.error('Get jobs error:', error);
    res.status(500).json({ message: 'Server error' });
  }
});

router.get('/:id', authenticateToken, async (req, res) => {
  try {
    const job = await Job.findById(req.params.id);
    if (!job) {
      return res.status(404).json({ message: 'Job not found' });
    }
    
    res.json(job);
  } catch (error) {
    console.error('Get job error:', error);
    res.status(500).json({ message: 'Server error' });
  }
});

router.post('/scrape', authenticateToken, async (req, res) => {
  try {
    const { keywords, locations } = req.body;
    
    const newJobs = await scrapeJobSites(keywords, locations);
    
    const savedJobs = [];
    for (const jobData of newJobs) {
      const existingJob = await Job.findOne({ url: jobData.url });
      if (!existingJob) {
        const job = new Job(jobData);
        await job.save();
        savedJobs.push(job);
      }
    }

    res.json({
      message: `Scraped ${newJobs.length} jobs, saved ${savedJobs.length} new jobs`,
      jobs: savedJobs
    });
  } catch (error) {
    console.error('Job scraping error:', error);
    res.status(500).json({ message: 'Server error during scraping' });
  }
});

router.post('/apply', authenticateToken, async (req, res) => {
  try {
    const { jobId, resumeId } = req.body;
    
    const job = await Job.findById(jobId);
    if (!job) {
      return res.status(404).json({ message: 'Job not found' });
    }

    const resume = await Resume.findById(resumeId);
    if (!resume) {
      return res.status(404).json({ message: 'Resume not found' });
    }

    const user = await User.findById(req.userId);
    
    const application = await applyToJob(job, user, resume);
    
    res.json({
      message: 'Job application submitted successfully',
      application
    });
  } catch (error) {
    console.error('Job application error:', error);
    res.status(500).json({ message: 'Server error during application' });
  }
});

async function applyToJob(job, user, resume) {
  const application = {
    jobId: job._id,
    userId: user._id,
    resumeId: resume._id,
    status: 'submitted',
    submissionDate: new Date(),
    jobData: job
  };

  return application;
}

module.exports = router;