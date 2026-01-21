const express = require('express');
const stripe = require('stripe')(process.env.STRIPE_SECRET_KEY);
const User = require('../models/User');
const { authenticateToken } = require('../middleware/auth');

const router = express.Router();

router.post('/create-checkout-session', authenticateToken, async (req, res) => {
  try {
    const { plan } = req.body;
    
    const plans = {
      premium: {
        price: 9.99,
        name: 'Premium Subscription',
        description: 'Unlimited job applications and AI features'
      },
      enterprise: {
        price: 29.99,
        name: 'Enterprise Subscription',
        description: 'All premium features plus priority support'
      }
    };

    const selectedPlan = plans[plan];
    if (!selectedPlan) {
      return res.status(400).json({ message: 'Invalid plan' });
    }

    const session = await stripe.checkout.sessions.create({
      payment_method_types: ['card'],
      line_items: [
        {
          price_data: {
            currency: 'usd',
            product_data: {
              name: selectedPlan.name,
              description: selectedPlan.description
            },
            unit_amount: Math.round(selectedPlan.price * 100),
          },
          quantity: 1,
        },
      ],
      mode: 'subscription',
      success_url: `${process.env.FRONTEND_URL}/payment-success?session_id={CHECKOUT_SESSION_ID}`,
      cancel_url: `${process.env.FRONTEND_URL}/payment-cancel`,
      metadata: {
        userId: req.userId.toString(),
        plan: plan
      }
    });

    res.json({ sessionId: session.id });
  } catch (error) {
    console.error('Stripe checkout error:', error);
    res.status(500).json({ message: 'Server error creating payment session' });
  }
});

router.post('/webhook', express.raw({ type: 'application/json' }), async (req, res) => {
  const sig = req.headers['stripe-signature'];
  let event;

  try {
    event = stripe.webhooks.constructEvent(
      req.body,
      sig,
      process.env.STRIPE_WEBHOOK_SECRET
    );
  } catch (err) {
    console.error('Webhook signature verification failed:', err.message);
    return res.status(400).send(`Webhook Error: ${err.message}`);
  }

  try {
    switch (event.type) {
      case 'checkout.session.completed':
        await handleCheckoutSessionCompleted(event.data.object);
        break;
      case 'invoice.payment_succeeded':
        await handleInvoicePaymentSucceeded(event.data.object);
        break;
      case 'customer.subscription.deleted':
        await handleSubscriptionDeleted(event.data.object);
        break;
    }

    res.json({ received: true });
  } catch (error) {
    console.error('Webhook handling error:', error);
    res.status(500).json({ message: 'Error handling webhook' });
  }
});

async function handleCheckoutSessionCompleted(session) {
  const userId = session.metadata.userId;
  const plan = session.metadata.plan;
  
  const subscriptionEndDate = new Date();
  subscriptionEndDate.setMonth(subscriptionEndDate.getMonth() + 1);

  await User.findByIdAndUpdate(userId, {
    subscription: plan,
    subscriptionEndDate: subscriptionEndDate,
    isVerified: true
  });
}

async function handleInvoicePaymentSucceeded(invoice) {
  const userId = invoice.metadata.userId;
  const plan = invoice.metadata.plan;
  
  const subscriptionEndDate = new Date();
  subscriptionEndDate.setMonth(subscriptionEndDate.getMonth() + 1);

  await User.findByIdAndUpdate(userId, {
    subscription: plan,
    subscriptionEndDate: subscriptionEndDate
  });
}

async function handleSubscriptionDeleted(subscription) {
  const userId = subscription.metadata.userId;
  
  await User.findByIdAndUpdate(userId, {
    subscription: 'free',
    subscriptionEndDate: null
  });
}

router.get('/plans', authenticateToken, async (req, res) => {
  try {
    const plans = [
      {
        name: 'free',
        price: 0,
        features: [
          'Basic job search',
          '1 resume upload',
          '5 job applications per month',
          'Email notifications'
        ]
      },
      {
        name: 'premium',
        price: 9.99,
        features: [
          'Unlimited job searches',
          '5 resume uploads',
          'Unlimited job applications',
          'AI resume parsing',
          'Job matching recommendations',
          'Priority support'
        ]
      },
      {
        name: 'enterprise',
        price: 29.99,
        features: [
          'All premium features',
          'Unlimited resume uploads',
          'Advanced AI job matching',
          'Resume optimization',
          'Dedicated account manager',
          'Custom job search criteria'
        ]
      }
    ];

    res.json(plans);
  } catch (error) {
    console.error('Get plans error:', error);
    res.status(500).json({ message: 'Server error' });
  }
});

router.get('/subscription', authenticateToken, async (req, res) => {
  try {
    const user = await User.findById(req.userId);
    res.json({
      plan: user.subscription,
      endDate: user.subscriptionEndDate,
      isActive: user.subscriptionEndDate > new Date()
    });
  } catch (error) {
    console.error('Get subscription error:', error);
    res.status(500).json({ message: 'Server error' });
  }
});

module.exports = router;