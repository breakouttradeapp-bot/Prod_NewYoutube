const Groq = require('groq-sdk');

let groqClient = null;

const getGroqClient = () => {
  if (!groqClient) {
    if (!process.env.GROQ_API_KEY) {
      throw new Error('GROQ_API_KEY is not configured');
    }
    groqClient = new Groq({ apiKey: process.env.GROQ_API_KEY });
  }
  return groqClient;
};

/**
 * Generate YouTube SEO content using Groq AI
 * @param {string} title - The YouTube video topic
 * @returns {Promise<{tags: string[], hashtags: string[], description: string}>}
 */
const generateSEOContent = async (title) => {
  const groq = getGroqClient();

  const prompt = `Generate YouTube SEO content for the following topic.

Topic: ${title}

Return ONLY a valid JSON object with exactly this structure (no markdown, no explanation):
{
  "tags": ["tag1", "tag2", "tag3", "tag4", "tag5", "tag6", "tag7", "tag8", "tag9", "tag10", "tag11", "tag12", "tag13", "tag14", "tag15"],
  "hashtags": ["#hashtag1", "#hashtag2", "#hashtag3", "#hashtag4", "#hashtag5", "#hashtag6", "#hashtag7", "#hashtag8", "#hashtag9", "#hashtag10", "#hashtag11", "#hashtag12", "#hashtag13", "#hashtag14", "#hashtag15"],
  "description": "A compelling SEO-optimized YouTube video description between 100 and 150 words. Include relevant keywords naturally. Make it engaging and informative. End with a call to action to like, subscribe and comment."
}

Requirements:
1. Provide exactly 15 unique YouTube tags (no # prefix, relevant keywords/phrases)
2. Provide exactly 15 hashtags (with # prefix, concise, trending style)
3. Write a 100-150 word SEO description that naturally includes keywords
4. Return ONLY valid JSON, nothing else`;

  const completion = await groq.chat.completions.create({
    model: 'llama-3.1-8b-instant',
    messages: [
      {
        role: 'system',
        content: 'You are a YouTube SEO expert. You always respond with valid JSON only. Never include markdown code blocks, backticks, or any text outside the JSON object.',
      },
      {
        role: 'user',
        content: prompt,
      },
    ],
    max_tokens: 1500,
    temperature: 0.7,
  });

  const responseText = completion.choices[0]?.message?.content?.trim();

  if (!responseText) {
    throw new Error('Empty response from AI service');
  }

  // Parse JSON response
  let parsed;
  try {
    // Strip any accidental markdown fences
    const cleaned = responseText.replace(/```json\n?/g, '').replace(/```\n?/g, '').trim();
    parsed = JSON.parse(cleaned);
  } catch (parseError) {
    console.error('Failed to parse AI response:', responseText);
    throw new Error('Invalid JSON response from AI service');
  }

  // Validate structure
  if (!Array.isArray(parsed.tags) || !Array.isArray(parsed.hashtags) || typeof parsed.description !== 'string') {
    throw new Error('AI response missing required fields');
  }

  // Ensure counts and clean data
  return {
    tags: parsed.tags.slice(0, 15).map(t => String(t).replace(/^#+/, '').trim()),
    hashtags: parsed.hashtags.slice(0, 15).map(h => {
      const cleaned = String(h).trim();
      return cleaned.startsWith('#') ? cleaned : `#${cleaned}`;
    }),
    description: String(parsed.description).trim(),
  };
};

module.exports = { generateSEOContent };
