const { generateSEOContent } = require('../services/groqService');

const generate = async (req, res, next) => {
  try {
    const { title } = req.body;

    console.log(`[GENERATE] ${new Date().toISOString()} - Topic: "${title}"`);

    const result = await generateSEOContent(title);

    console.log(`[SUCCESS] ${new Date().toISOString()} - Generated for: "${title}"`);

    return res.status(200).json({
      success: true,
      topic: title,
      tags: result.tags,
      hashtags: result.hashtags,
      description: result.description,
    });
  } catch (error) {
    console.error(`[CONTROLLER ERROR] ${error.message}`);
    next(error);
  }
};

module.exports = { generate };
