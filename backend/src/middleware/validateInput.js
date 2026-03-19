const Joi = require('joi');

const generateSchema = Joi.object({
  title: Joi.string()
    .trim()
    .min(1)
    .max(200)
    .required()
    .messages({
      'string.empty': 'Title cannot be empty',
      'string.min': 'Title must be at least 1 character',
      'string.max': 'Title cannot exceed 200 characters',
      'any.required': 'Title is required',
    }),
});

const validateInput = (req, res, next) => {
  const { error, value } = generateSchema.validate(req.body, { abortEarly: false });

  if (error) {
    const messages = error.details.map(d => d.message);
    return res.status(400).json({
      error: 'Validation failed',
      details: messages,
    });
  }

  req.body = value; // Use sanitized/trimmed value
  next();
};

module.exports = validateInput;
