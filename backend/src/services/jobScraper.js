const axios = require('axios');
const cheerio = require('cheerio');

const jobSites = [
  {
    name: 'Indeed',
    baseUrl: 'https://www.indeed.com',
    searchPath: '/jobs',
    params: { q: '{keyword}', l: '{location}' }
  },
  {
    name: 'LinkedIn',
    baseUrl: 'https://www.linkedin.com',
    searchPath: '/jobs/search',
    params: { keywords: '{keyword}', location: '{location}' }
  },
  {
    name: 'Glassdoor',
    baseUrl: 'https://www.glassdoor.com',
    searchPath: '/Job/jobs.htm',
    params: { keyword: '{keyword}', location: '{location}' }
  }
];

async function scrapeJobSites(keywords, locations) {
  try {
    const allJobs = [];

    for (const site of jobSites) {
      for (const keyword of keywords) {
        for (const location of locations) {
          const jobs = await scrapeJobSite(site, keyword, location);
          allJobs.push(...jobs);
        }
      }
    }

    return dedupeJobs(allJobs);
  } catch (error) {
    console.error('Job scraping error:', error);
    return [];
  }
}

async function scrapeJobSite(site, keyword, location) {
  try {
    const searchUrl = buildSearchUrl(site, keyword, location);
    
    const response = await axios.get(searchUrl, {
      headers: {
        'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36',
        'Accept-Language': 'en-US,en;q=0.9'
      },
      timeout: 30000
    });

    const $ = cheerio.load(response.data);
    const jobs = [];

    switch (site.name) {
      case 'Indeed':
        jobs.push(...parseIndeedJobs($, site));
        break;
      case 'LinkedIn':
        jobs.push(...parseLinkedInJobs($, site));
        break;
      case 'Glassdoor':
        jobs.push(...parseGlassdoorJobs($, site));
        break;
    }

    return jobs;
  } catch (error) {
    console.error(`Error scraping ${site.name}:`, error.message);
    return [];
  }
}

function buildSearchUrl(site, keyword, location) {
  const params = new URLSearchParams();
  
  Object.keys(site.params).forEach(key => {
    const value = site.params[key]
      .replace('{keyword}', encodeURIComponent(keyword))
      .replace('{location}', encodeURIComponent(location));
    params.append(key, value);
  });

  return `${site.baseUrl}${site.searchPath}?${params.toString()}`;
}

function parseIndeedJobs($, site) {
  const jobs = [];
  
  $('.jobsearch-Result').each((index, element) => {
    try {
      const title = $(element).find('.jobTitle a').text().trim();
      const company = $(element).find('.companyName').text().trim();
      const location = $(element).find('.companyLocation').text().trim();
      const salary = $(element).find('.metadata.salary-snippet').text().trim();
      const url = $(element).find('.jobTitle a').attr('href');
      
      if (title && company && location) {
        jobs.push({
          title,
          company,
          location,
          salary,
          url: url ? site.baseUrl + url : '',
          source: 'Indeed'
        });
      }
    } catch (error) {
      console.error('Error parsing Indeed job:', error);
    }
  });
  
  return jobs;
}

function parseLinkedInJobs($, site) {
  const jobs = [];
  
  $('.base-search-card').each((index, element) => {
    try {
      const title = $(element).find('.base-search-card__title').text().trim();
      const company = $(element).find('.base-search-card__subtitle').text().trim();
      const location = $(element).find('.job-search-card__location').text().trim();
      const url = $(element).find('.base-card__full-link').attr('href');
      
      if (title && company && location) {
        jobs.push({
          title,
          company,
          location,
          url: url || '',
          source: 'LinkedIn'
        });
      }
    } catch (error) {
      console.error('Error parsing LinkedIn job:', error);
    }
  });
  
  return jobs;
}

function parseGlassdoorJobs($, site) {
  const jobs = [];
  
  $('.JobCard').each((index, element) => {
    try {
      const title = $(element).find('.JobCard_jobTitle___7I6y').text().trim();
      const company = $(element).find('.JobCard_companyName__lZl3A').text().trim();
      const location = $(element).find('.JobCard_location__rCz3x').text().trim();
      const salary = $(element).find('.JobCard_salary__m2UYv').text().trim();
      const url = $(element).find('.JobCard_jobTitle___7I6y').attr('href');
      
      if (title && company && location) {
        jobs.push({
          title,
          company,
          location,
          salary,
          url: url ? site.baseUrl + url : '',
          source: 'Glassdoor'
        });
      }
    } catch (error) {
      console.error('Error parsing Glassdoor job:', error);
    }
  });
  
  return jobs;
}

function dedupeJobs(jobs) {
  const uniqueJobs = [];
  const seenTitles = new Set();
  
  for (const job of jobs) {
    const key = `${job.title.toLowerCase()}-${job.company.toLowerCase()}-${job.location.toLowerCase()}`;
    if (!seenTitles.has(key)) {
      seenTitles.add(key);
      uniqueJobs.push(job);
    }
  }
  
  return uniqueJobs;
}

module.exports = {
  scrapeJobSites
};